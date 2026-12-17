package miuki.su.manager.client;

import miuki.su.MiukiClient;
import miuki.su.account.AccountEntitlements;
import miuki.su.api.ApiAccessTokenProvider;
import miuki.su.config.PublicProfileUser;
import miuki.su.friend.FriendModel;
import miuki.su.friend.FriendRequestModel;
import miuki.su.friend.IncomingFriendRequest;
import miuki.su.friend.LocalOnlineFriend;
import miuki.su.friend.OnlineFriend;
import miuki.su.friend.OnlineStatus;
import miuki.su.friend.OutgoingFriendRequest;
import miuki.su.friend.PartyInvite;
import miuki.su.friend.PartyState;
import miuki.su.friend.ui.OnlineFriendUiHelper;
import miuki.su.friend.ui.OnlineFriendsFrame;
import miuki.su.friend.ui.PartyMemberRow;
import miuki.su.friend.ui.PartyMemberTextStatusComponent;
import miuki.su.module.none.ClientSettings;
import miuki.su.notification.NotificationType;
import miuki.su.protocol.ZeusClient;
import miuki.su.protocol.ZeusConnectionManager;
import miuki.su.protocol.event.FriendChatMessageEvent;
import miuki.su.protocol.event.FriendMinecraftProfileUpdateEvent;
import miuki.su.protocol.event.FriendModelUpdateEvent;
import miuki.su.protocol.event.FriendPresenceStateEvent;
import miuki.su.protocol.event.FriendRemovedEvent;
import miuki.su.protocol.event.FriendRequestEvent;
import miuki.su.protocol.event.FriendRequestReceivedEvent;
import miuki.su.protocol.event.FriendRequestRemovedEvent;
import miuki.su.protocol.event.FriendRequestSentEvent;
import miuki.su.protocol.event.FriendServerAddressEvent;
import miuki.su.protocol.event.FriendVisibilityUpdateEvent;
import miuki.su.protocol.event.GroupChatMessageEvent;
import miuki.su.protocol.event.GroupCreatedEvent;
import miuki.su.protocol.event.GroupDeletedEvent;
import miuki.su.protocol.event.GroupInviteAcceptedEvent;
import miuki.su.protocol.event.GroupInviteSentEvent;
import miuki.su.protocol.event.GroupLeftEvent;
import miuki.su.protocol.event.GroupOptionUpdatedEvent;
import miuki.su.protocol.event.InitialOnlineFriendStateEvent;
import miuki.su.protocol.event.OnlineEventDispatcher;
import miuki.su.protocol.event.PartyInviteReceivedEvent;
import miuki.su.protocol.event.PartyInviteRemovedEvent;
import miuki.su.protocol.event.PartyLeaderChangedEvent;
import miuki.su.protocol.event.PartyMemberAction;
import miuki.su.protocol.event.PartyMemberUpdateEvent;
import miuki.su.protocol.event.UserDisplayNameChangedEvent;
import miuki.su.protocol.packet.AuthenticationResponsePacket;
import miuki.su.ui.click.frame.impl.online.OnlineConnectionSettingsFrame;
import miuki.su.utils.TimerUtil;
import miuki.su.value.Value;
import io.netty.channel.Channel;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import org.jetbrains.annotations.Nullable;

public class OnlineConnectionManager {
    private long nextReconnectAt = -1L;
    private boolean hasConnectedSuccessfully = false;
    public static final OnlineConnectionManager INSTANCE;
    private OnlineAccountState accountState;
    private final TimerUtil friendRequestNotificationTimer;
    private static final String JOINED_PARTY_SUFFIX;
    private boolean initializationStarted = false;
    private boolean manualDisconnectRequested = false;
    private boolean listenersRegistered = false;
    private OnlineConnectionState connectionState = OnlineConnectionState.OFFLINE;
    @Nullable
    private Thread connectionThread;
    private final OnlineSettings settings;
    private final GlobalSettingsController globalSettingsController;
    @Nullable
    private OnlineDisconnectReason disconnectReason;
    private int reconnectAttemptCount;

    private static void updateConnectionStateUi(OnlineConnectionState onlineConnectionState) {
        OnlineConnectionSettingsFrame.updateConnectionStateIfCreated(onlineConnectionState);
    }

    private static void handleFriendRequestReceived(FriendRequestReceivedEvent friendRequestReceivedEvent) {
        MiukiClient.INSTANCE.getOnlineManager().getFriendRequestManager().addRequest(new IncomingFriendRequest(friendRequestReceivedEvent.q()));
    }

    public void setManualDisconnectRequested(boolean manualDisconnectRequested) {
        this.manualDisconnectRequested = manualDisconnectRequested;
    }

    public OnlineAccountState getAccountState() {
        return this.accountState;
    }

    private static void handlePartyLeaderChanged(PartyLeaderChangedEvent partyLeaderChangedEvent) {
        PartyState partyState = MiukiClient.INSTANCE.getOnlineManager().getPartyManager().getCurrentParty();
        if (partyState == null) {
            return;
        }
        OnlineFriend onlineFriend = partyState.findMember(partyLeaderChangedEvent.z());
        if (onlineFriend == null) {
            return;
        }
        partyState.setLeader(onlineFriend);
    }

    private void handleDisconnected(AtomicReference<Thread> connectionThreadReference) {
        OnlineDisconnectReason onlineDisconnectReason = this.disconnectReason;
        OnlineConnectionState onlineConnectionState = this.connectionState;
        if (onlineConnectionState == OnlineConnectionState.OUTDATED_CLIENT) {
            return;
        }
        if (onlineConnectionState != OnlineConnectionState.OUTDATED_SERVER) {
            this.setConnectionState(OnlineConnectionState.OFFLINE);
        }
        if (onlineDisconnectReason == OnlineDisconnectReason.LOGGED_IN_FROM_ANOTHER_LOCATION) {
            ClientSettings.getFrame(OnlineFriendsFrame.class).closeRegistrationIfOpen();
            return;
        }
        if (onlineDisconnectReason == OnlineDisconnectReason.BANNED) {
            this.setAccountState(OnlineAccountState.BANNED);
            return;
        }
        if (!this.manualDisconnectRequested && (onlineDisconnectReason == null || onlineDisconnectReason.allowsAutomaticReconnect())) {
            int reconnectDelaySeconds;
            if ((reconnectDelaySeconds = 5 * ++this.reconnectAttemptCount) > 30 || onlineConnectionState == OnlineConnectionState.OUTDATED_SERVER) {
                reconnectDelaySeconds = 30;
            }
            try {
                int reconnectDelayMillis = reconnectDelaySeconds * 1000;
                this.nextReconnectAt = System.currentTimeMillis() + reconnectDelayMillis;
                Thread.sleep(reconnectDelayMillis);
            }
            catch (InterruptedException interruptedException) {
                this.nextReconnectAt = -1L;
                return;
            }
            if (this.connectionThread == connectionThreadReference.get()) {
                this.connect();
            }
            this.nextReconnectAt = -1L;
        }
    }

    private static void updateAccountStateUi(OnlineAccountState onlineAccountState, OnlineConnectionState onlineConnectionState) {
        OnlineConnectionSettingsFrame.updateAccountStateIfCreated(onlineAccountState, onlineConnectionState);
    }

    private static OnlineFriend createFriendFromRequestEvent(FriendRequestEvent friendRequestEvent) {
        return new OnlineFriend(friendRequestEvent.f());
    }

    public OnlineConnectionState getConnectionState() {
        return this.connectionState;
    }

    private static void forwardAcceptedParty(Consumer<PartyState> partyConsumer, GroupInviteAcceptedEvent groupInviteAcceptedEvent) {
        partyConsumer.accept(groupInviteAcceptedEvent.P());
    }

    private static void handleFriendServerAddress(FriendServerAddressEvent friendServerAddressEvent) {
        OnlineFriend onlineFriend = MiukiClient.INSTANCE.getOnlineManager().getFriendCache().getFriend(friendServerAddressEvent.a());
        if (onlineFriend != null) {
            onlineFriend.setMinecraftServer(friendServerAddressEvent.Z());
        }
    }

    public void cancelConnectionAttempt() {
        this.disconnect();
        this.nextReconnectAt = -1L;
        if (this.connectionThread != null) {
            try {
                this.connectionThread.interrupt();
                this.connectionThread = null;
            }
            catch (Throwable throwable) {
                MiukiClient.logThrowable(throwable);
            }
        }
        this.setConnectionState(OnlineConnectionState.OFFLINE);
    }

    private static void handleGroupDeleted(Runnable clearPartyState, GroupDeletedEvent groupDeletedEvent) {
        clearPartyState.run();
    }

    private static void handleGroupInviteSent(GroupInviteSentEvent groupInviteSentEvent) {
        PartyState partyState = MiukiClient.INSTANCE.getOnlineManager().getPartyManager().getCurrentParty();
        if (partyState == null) {
            return;
        }
        partyState.addInvitedUser(groupInviteSentEvent.n());
    }

    private void authenticate() {
        String accessToken = ApiAccessTokenProvider.getAccessToken();
        ZeusConnectionManager.T().u().J(accessToken, this::handleAuthenticationSuccess);
    }

    @Nullable
    public OnlineDisconnectReason getDisconnectReason() {
        return this.disconnectReason;
    }

    private static void handlePartyInviteReceived(PartyInviteReceivedEvent partyInviteReceivedEvent) {
        PartyInvite partyInvite = new PartyInvite(MiukiClient.INSTANCE.getOnlineManager().getFriendCache().getOrCreateFriend(partyInviteReceivedEvent.R().getId(), () -> OnlineConnectionManager.createFriendFromPartyInvite(partyInviteReceivedEvent)));
        MiukiClient.INSTANCE.getOnlineManager().getPartyManager().addInvite(partyInvite);
    }

    private static void handleGroupOptionUpdated(GroupOptionUpdatedEvent groupOptionUpdatedEvent) {
        PartyState partyState = MiukiClient.INSTANCE.getOnlineManager().getPartyManager().getCurrentParty();
        if (partyState == null) {
            return;
        }
        Value<?, ?> value = partyState.getOptions().get((Object)groupOptionUpdatedEvent.j());
        if (value != null) {
            ((Value)value).setValue(groupOptionUpdatedEvent.U());
        }
    }

    private static OnlineFriend createFriendFromModelUpdate(FriendModelUpdateEvent friendModelUpdateEvent) {
        return new OnlineFriend(friendModelUpdateEvent.q());
    }

    public boolean isCurrentAccountUser(long userId) {
        long currentUserId = MiukiClient.INSTANCE.getAccountInfo().getUserId();
        return currentUserId != -1L && currentUserId == userId;
    }

    private static OnlineFriend createFriendFromPartyInvite(PartyInviteReceivedEvent partyInviteReceivedEvent) {
        return new OnlineFriend(partyInviteReceivedEvent.R());
    }

    public void setAccountState(OnlineAccountState onlineAccountState) {
        this.accountState = onlineAccountState;
        OnlineConnectionState onlineConnectionState = this.connectionState;
        ClientSettings.UI_EXECUTOR.execute(() -> OnlineConnectionManager.updateAccountStateUi(onlineAccountState, onlineConnectionState));
    }

    private static void handleGroupChatMessage(GroupChatMessageEvent groupChatMessageEvent) {
        OnlineFriend onlineFriend = MiukiClient.INSTANCE.getOnlineFriendManager().getByUser(groupChatMessageEvent.V());
        if (onlineFriend == null) {
            return;
        }
        OnlineFriendUiHelper.addFriendChatMessage(onlineFriend, onlineFriend, groupChatMessageEvent.K());
    }

    public long getNextReconnectAt() {
        return this.nextReconnectAt;
    }

    private void runConnectionAttempt(AtomicReference<Thread> connectionThreadReference) {
        try {
            this.manualDisconnectRequested = false;
            ZeusConnectionManager.T().V(this::handleTransportConnected, () -> this.handleDisconnected(connectionThreadReference));
        }
        catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    private static void handlePartyInviteRemoved(PartyInviteRemovedEvent partyInviteRemovedEvent) {
        PartyState partyState = MiukiClient.INSTANCE.getOnlineManager().getPartyManager().getCurrentParty();
        if (partyState == null) {
            return;
        }
        partyState.removeInvitedUser(partyInviteRemovedEvent.D());
    }

    private static void handleFriendRequestEvent(FriendRequestEvent friendRequestEvent) {
        PartyInvite partyInvite = MiukiClient.INSTANCE.getOnlineManager().getPartyManager().getInvite(MiukiClient.INSTANCE.getOnlineManager().getFriendCache().getOrCreateFriend(friendRequestEvent.f().getId(), () -> OnlineConnectionManager.createFriendFromRequestEvent(friendRequestEvent)));
        if (partyInvite == null) {
            return;
        }
        MiukiClient.INSTANCE.getOnlineManager().getPartyManager().removeInvite(partyInvite);
    }

    private static void forwardCreatedParty(Consumer<PartyState> partyConsumer, GroupCreatedEvent groupCreatedEvent) {
        partyConsumer.accept(groupCreatedEvent.V());
    }

    public GlobalSettingsController getGlobalSettingsController() {
        return this.globalSettingsController;
    }

    public void disconnect() {
        Channel channel = ZeusConnectionManager.T().u().D();
        if (channel == null) {
            return;
        }
        INSTANCE.setManualDisconnectRequested(true);
        channel.close();
        INSTANCE.setConnectionState(OnlineConnectionState.OFFLINE);
    }

    public OnlineSettings getSettings() {
        return this.settings;
    }

    private void handleInitializationFailure() {
        this.setAccountState(OnlineAccountState.REGISTRATION_OFFLINE);
        ClientSettings.getFrame(OnlineFriendsFrame.class).showRegistration();
        this.initializationStarted = false;
    }

    private void setupListeners() {
        if (this.listenersRegistered) {
            return;
        }
        this.listenersRegistered = true;
        OnlineEventDispatcher.O.M(InitialOnlineFriendStateEvent.class, OnlineConnectionManager::handleInitialOnlineFriendState);
        OnlineEventDispatcher.O.M(FriendModelUpdateEvent.class, this::handleFriendModelUpdate);
        OnlineEventDispatcher.O.M(FriendPresenceStateEvent.class, OnlineConnectionManager::handleFriendPresenceState);
        OnlineEventDispatcher.O.M(FriendRemovedEvent.class, OnlineConnectionManager::handleFriendRemoved);
        OnlineEventDispatcher.O.M(FriendRequestReceivedEvent.class, OnlineConnectionManager::handleFriendRequestReceived);
        OnlineEventDispatcher.O.M(FriendRequestRemovedEvent.class, OnlineConnectionManager::handleFriendRequestRemoved);
        OnlineEventDispatcher.O.M(FriendRequestSentEvent.class, OnlineConnectionManager::handleFriendRequestSent);
        OnlineEventDispatcher.O.M(GroupChatMessageEvent.class, OnlineConnectionManager::handleGroupChatMessage);
        Consumer<PartyState> partyConsumer = OnlineConnectionManager::setCurrentPartyIfAbsent;
        OnlineEventDispatcher.O.M(GroupCreatedEvent.class, event -> OnlineConnectionManager.forwardCreatedParty(partyConsumer, event));
        OnlineEventDispatcher.O.M(GroupInviteAcceptedEvent.class, event -> OnlineConnectionManager.forwardAcceptedParty(partyConsumer, event));
        Runnable clearPartyState = OnlineConnectionManager::clearPartyState;
        OnlineEventDispatcher.O.M(GroupDeletedEvent.class, event -> OnlineConnectionManager.handleGroupDeleted(clearPartyState, event));
        OnlineEventDispatcher.O.M(GroupLeftEvent.class, event -> OnlineConnectionManager.handleGroupLeft(clearPartyState, event));
        OnlineEventDispatcher.O.M(PartyInviteReceivedEvent.class, OnlineConnectionManager::handlePartyInviteReceived);
        OnlineEventDispatcher.O.M(FriendRequestEvent.class, OnlineConnectionManager::handleFriendRequestEvent);
        OnlineEventDispatcher.O.M(GroupInviteSentEvent.class, OnlineConnectionManager::handleGroupInviteSent);
        OnlineEventDispatcher.O.M(PartyInviteRemovedEvent.class, OnlineConnectionManager::handlePartyInviteRemoved);
        OnlineEventDispatcher.O.M(PartyMemberUpdateEvent.class, event -> OnlineConnectionManager.handlePartyMemberUpdate(clearPartyState, event));
        OnlineEventDispatcher.O.M(PartyLeaderChangedEvent.class, OnlineConnectionManager::handlePartyLeaderChanged);
        OnlineEventDispatcher.O.M(FriendChatMessageEvent.class, OnlineConnectionManager::handleFriendChatMessage);
        OnlineEventDispatcher.O.M(GroupOptionUpdatedEvent.class, OnlineConnectionManager::handleGroupOptionUpdated);
        OnlineEventDispatcher.O.M(FriendMinecraftProfileUpdateEvent.class, OnlineConnectionManager::handleFriendMinecraftProfileUpdate);
        OnlineEventDispatcher.O.M(FriendVisibilityUpdateEvent.class, OnlineConnectionManager::handleFriendVisibilityUpdate);
        OnlineEventDispatcher.O.M(UserDisplayNameChangedEvent.class, OnlineConnectionManager::handleUserDisplayNameChanged);
        OnlineEventDispatcher.O.M(FriendServerAddressEvent.class, OnlineConnectionManager::handleFriendServerAddress);
    }

    private void handleAuthenticationSuccess(AuthenticationResponsePacket authenticationResponsePacket) {
        this.reconnectAttemptCount = 0;
        ClientSettings.getFrame(OnlineFriendsFrame.class).closeRegistrationPopup();
        this.setConnectionState(OnlineConnectionState.ONLINE);
        this.hasConnectedSuccessfully = true;
    }

    private void handleFriendModelUpdate(FriendModelUpdateEvent friendModelUpdateEvent) {
        OnlineFriend onlineFriend = MiukiClient.INSTANCE.getOnlineManager().getFriendCache().getOrCreateFriend(friendModelUpdateEvent.q().getUserId(), () -> OnlineConnectionManager.createFriendFromModelUpdate(friendModelUpdateEvent));
        onlineFriend.updateFrom(friendModelUpdateEvent.q());
        MiukiClient.INSTANCE.getOnlineFriendManager().addFriend(onlineFriend);
        MiukiClient.INSTANCE.getOnlineManager().getFriendRequestManager().removeRequestsForFriend(onlineFriend);
        Boolean syncWithFriends = this.getSettings().getPayload().getFriendStates().get(onlineFriend.getUser().getId());
        if (syncWithFriends != null) {
            onlineFriend.setSyncWithFriends(syncWithFriends);
        }
        OnlineFriendUiHelper.refreshFriendLists();
    }

    public OnlineConnectionManager() {
        this.accountState = OnlineAccountState.CONNECTING;
        this.friendRequestNotificationTimer = new TimerUtil();
        this.settings = new OnlineSettings();
        this.globalSettingsController = new GlobalSettingsController();
    }

    private static void handleFriendPresenceState(FriendPresenceStateEvent friendPresenceStateEvent) {
        OnlineFriend onlineFriend = MiukiClient.INSTANCE.getOnlineFriendManager().getByUser(friendPresenceStateEvent.f());
        if (onlineFriend == null) {
            return;
        }
        onlineFriend.setStatus(OnlineStatus.fromPresenceState(friendPresenceStateEvent.O()));
        OnlineFriendUiHelper.refreshFriendLists();
    }

    private static OnlineFriend createFriendFromPartyMemberUpdate(PartyMemberUpdateEvent partyMemberUpdateEvent) {
        return new OnlineFriend(partyMemberUpdateEvent.S());
    }

    static {
        JOINED_PARTY_SUFFIX = " joined the party";
        INSTANCE = new OnlineConnectionManager();
    }

    private static void handleFriendRequestRemoved(FriendRequestRemovedEvent friendRequestRemovedEvent) {
        MiukiClient.INSTANCE.getOnlineManager().getFriendRequestManager().removeRequestById(friendRequestRemovedEvent.v());
    }

    private static void handleInitialOnlineFriendState(InitialOnlineFriendStateEvent initialOnlineFriendStateEvent) {
        MiukiClient.INSTANCE.getOnlineManager().clearOnlineState();
        ZeusClient zeusClient = ZeusConnectionManager.T().u();
        MiukiClient.INSTANCE.getOnlineManager().getLocalFriend().setDisplayName(zeusClient.i().getDisplayName());
        for (FriendModel friendModel : initialOnlineFriendStateEvent.q()) {
            new FriendModelUpdateEvent(zeusClient, friendModel).u();
        }
        for (FriendRequestModel friendRequestModel : initialOnlineFriendStateEvent.z()) {
            new FriendRequestReceivedEvent(zeusClient, friendRequestModel).u();
        }
        for (FriendRequestModel friendRequestModel : initialOnlineFriendStateEvent.Z()) {
            new FriendRequestSentEvent(zeusClient, friendRequestModel).u();
        }
    }

    private static void clearPartyState() {
        PartyState partyState = MiukiClient.INSTANCE.getOnlineManager().getPartyManager().getCurrentParty();
        if (partyState == null) {
            return;
        }
        MiukiClient.INSTANCE.getOnlineManager().getPartyManager().setCurrentParty(null);
        MiukiClient.INSTANCE.getOnlineManager().getLocalFriend().setGroupRole(-1);
        for (OnlineFriend onlineFriend : MiukiClient.INSTANCE.getOnlineManager().getFriendCache().getFriends()) {
            onlineFriend.setGroupRole(-1);
        }
    }

    private static void handleFriendVisibilityUpdate(FriendVisibilityUpdateEvent friendVisibilityUpdateEvent) {
        OnlineFriend onlineFriend = MiukiClient.INSTANCE.getOnlineManager().getFriendCache().getFriend(friendVisibilityUpdateEvent.N());
        if (onlineFriend != null) {
            onlineFriend.setVisible(friendVisibilityUpdateEvent.q());
        }
    }

    private static void handleFriendChatMessage(FriendChatMessageEvent friendChatMessageEvent) {
        PartyState partyState = MiukiClient.INSTANCE.getOnlineManager().getPartyManager().getCurrentParty();
        if (partyState == null) {
            return;
        }
        OnlineFriend onlineFriend = partyState.findMember(friendChatMessageEvent.U());
        if (onlineFriend == null) {
            return;
        }
        PartyMemberTextStatusComponent partyMemberTextStatusComponent = new PartyMemberTextStatusComponent(friendChatMessageEvent.g());
        if (friendChatMessageEvent.U().equals(MiukiClient.INSTANCE.getOnlineManager().getLocalFriend().getUser())) {
            partyState.addChatRow(new PartyMemberRow(MiukiClient.INSTANCE.getOnlineManager().getLocalFriend(), partyMemberTextStatusComponent));
        } else {
            partyState.addChatRow(new PartyMemberRow(onlineFriend, partyMemberTextStatusComponent));
        }
    }

    private static void handleFriendRemoved(FriendRemovedEvent friendRemovedEvent) {
        OnlineFriend onlineFriend = MiukiClient.INSTANCE.getOnlineFriendManager().getByUser(friendRemovedEvent.f());
        if (onlineFriend == null) {
            return;
        }
        MiukiClient.INSTANCE.getFriendManager().removeFriend(onlineFriend.getExternalFriend());
        MiukiClient.INSTANCE.getOnlineFriendManager().removeFriend(onlineFriend);
    }

    private static void handleGroupLeft(Runnable clearPartyState, GroupLeftEvent groupLeftEvent) {
        clearPartyState.run();
    }

    private static void handleFriendRequestSent(FriendRequestSentEvent friendRequestSentEvent) {
        MiukiClient.INSTANCE.getOnlineManager().getFriendRequestManager().addRequest(new OutgoingFriendRequest(friendRequestSentEvent.q()));
    }

    public boolean isManualDisconnectRequested() {
        return this.manualDisconnectRequested;
    }

    private static void handleUserDisplayNameChanged(UserDisplayNameChangedEvent userDisplayNameChangedEvent) {
        OnlineFriend onlineFriend;
        if (userDisplayNameChangedEvent.R() == MiukiClient.INSTANCE.getOnlineManager().getLocalFriend().getUser().getId()) {
            MiukiClient.INSTANCE.getOnlineManager().getLocalFriend().setDisplayName(userDisplayNameChangedEvent.v());
        }
        if ((onlineFriend = MiukiClient.INSTANCE.getOnlineManager().getFriendCache().getFriend(userDisplayNameChangedEvent.R())) != null) {
            onlineFriend.setDisplayName(userDisplayNameChangedEvent.v());
        }
    }

    public void setDisconnectReason(@Nullable OnlineDisconnectReason onlineDisconnectReason) {
        this.disconnectReason = onlineDisconnectReason;
    }

    private static void handleFriendMinecraftProfileUpdate(FriendMinecraftProfileUpdateEvent friendMinecraftProfileUpdateEvent) {
        OnlineFriend onlineFriend = MiukiClient.INSTANCE.getOnlineManager().getFriendCache().getFriend(friendMinecraftProfileUpdateEvent.b());
        if (onlineFriend != null) {
            onlineFriend.updateMinecraftProfile(friendMinecraftProfileUpdateEvent.h(), friendMinecraftProfileUpdateEvent.b$src$Ljava_lang_String_$171yzxt());
        }
    }

    private void handleTransportConnected() {
        if (!this.hasConnectedSuccessfully) {
            this.friendRequestNotificationTimer.reset();
        }
        this.authenticate();
    }

    public boolean hasConnectedSuccessfully() {
        return this.hasConnectedSuccessfully;
    }

    public TimerUtil getFriendRequestNotificationTimer() {
        return this.friendRequestNotificationTimer;
    }

    private static void setCurrentPartyIfAbsent(PartyState partyState) {
        PartyState currentParty = MiukiClient.INSTANCE.getOnlineManager().getPartyManager().getCurrentParty();
        if (currentParty != null) {
            return;
        }
        LocalOnlineFriend localOnlineFriend = MiukiClient.INSTANCE.getOnlineManager().getLocalFriend();
        OnlineFriend onlineFriend = partyState.findMember(localOnlineFriend.getUser());
        if (onlineFriend != null) {
            localOnlineFriend.setGroupRole(onlineFriend.getGroupRole());
        }
        MiukiClient.INSTANCE.getOnlineManager().getPartyManager().setCurrentParty(partyState);
    }

    public void connect() {
        if (!this.connectionState.isOfflineState()) {
            return;
        }
        this.setDisconnectReason(null);
        this.setConnectionState(OnlineConnectionState.CONNECTING);
        if (this.connectionThread != null) {
            try {
                this.connectionThread.interrupt();
                this.connectionThread = null;
            }
            catch (Throwable throwable) {
                MiukiClient.logThrowable(throwable);
            }
        }
        AtomicReference<Thread> connectionThreadReference = new AtomicReference<Thread>();
        Thread thread = new Thread(() -> this.runConnectionAttempt(connectionThreadReference));
        connectionThreadReference.set(thread);
        thread.start();
        this.connectionThread = thread;
    }

    private static void handlePartyMemberUpdate(Runnable clearPartyState, PartyMemberUpdateEvent partyMemberUpdateEvent) {
        PartyState partyState = MiukiClient.INSTANCE.getOnlineManager().getPartyManager().getCurrentParty();
        if (partyState == null) {
            return;
        }
        OnlineFriend onlineFriend = MiukiClient.INSTANCE.getOnlineManager().getFriendCache().getOrCreateFriend(partyMemberUpdateEvent.S().getUserId(), () -> OnlineConnectionManager.createFriendFromPartyMemberUpdate(partyMemberUpdateEvent));
        if (partyMemberUpdateEvent.q() == PartyMemberAction.ADD) {
            partyState.removeInvitedUser(onlineFriend);
            partyState.addMember(onlineFriend);
            onlineFriend.setGroupRole(partyMemberUpdateEvent.S().getGroupRole());
            MiukiClient.INSTANCE.getNotificationManager().show(onlineFriend.getDisplayName() + JOINED_PARTY_SUFFIX, "", NotificationType.FRIENDS_PARTY_GENERAL, 3000L);
        } else {
            if (onlineFriend.equals(MiukiClient.INSTANCE.getOnlineManager().getLocalFriend())) {
                clearPartyState.run();
            } else {
                partyState.removeMember(onlineFriend);
            }
            onlineFriend.setGroupRole(-1);
        }
    }

    public void setConnectionState(OnlineConnectionState onlineConnectionState) {
        if (onlineConnectionState == OnlineConnectionState.OFFLINE && this.connectionState != onlineConnectionState) {
            MiukiClient.INSTANCE.getOnlineManager().clearOnlineState();
            ClientSettings.getFrame(OnlineFriendsFrame.class).refreshOnlineData();
        }
        this.connectionState = onlineConnectionState;
        ClientSettings.UI_EXECUTOR.execute(() -> OnlineConnectionManager.updateConnectionStateUi(onlineConnectionState));
    }

    public void initialize() throws Exception {
        if (this.initializationStarted) {
            return;
        }
        this.initializationStarted = true;
        this.setupListeners();
        this.setAccountState(OnlineAccountState.CONNECTING);
        Runnable initializationFailureHandler = this::handleInitializationFailure;
        this.globalSettingsController.load();
        try {
            AccountEntitlements accountEntitlements = MiukiClient.INSTANCE.getAccountInfo().getEntitlements();
            boolean licensed = accountEntitlements.isLicensed();
            boolean registered = accountEntitlements.isRegistered();
            boolean banned = accountEntitlements.isBanned();
            if (banned) {
                this.setAccountState(OnlineAccountState.BANNED);
            } else if (registered) {
                this.setAccountState(OnlineAccountState.REGISTERED);
                this.settings.initialize();
                if (this.settings.getAutoLogin().getEffectiveValue().booleanValue()) {
                    this.connect();
                } else {
                    ClientSettings.getFrame(OnlineFriendsFrame.class).getModeToggle().setLeftSelected(false);
                }
            } else {
                this.setAccountState(OnlineAccountState.UNREGISTERED);
                ClientSettings.getFrame(OnlineFriendsFrame.class).closeRegistrationIfOpen();
                ClientSettings.getFrame(OnlineFriendsFrame.class).switchToMinecraftFriends();
            }
        }
        catch (Throwable throwable) {
            initializationFailureHandler.run();
        }
    }

    private static Throwable passthroughThrowable(Throwable throwable) {
        return throwable;
    }

    public boolean isCurrentUser(@Nullable PublicProfileUser publicProfileUser) {
        long currentUserId = MiukiClient.INSTANCE.getAccountInfo().getUserId();
        return publicProfileUser != null && currentUserId != -1L && currentUserId == publicProfileUser.getUserId();
    }
}
