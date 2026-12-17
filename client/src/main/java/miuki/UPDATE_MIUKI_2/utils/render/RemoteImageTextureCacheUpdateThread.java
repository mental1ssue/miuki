package miuki.su.utils.render;

import miuki.su.MiukiClient;
import miuki.su.utils.SleepUtil;
import miuki.su.utils.render.RemoteImageTextureCache;
import miuki.su.utils.render.RemoteImageTextureManager;

class RemoteImageTextureCacheUpdateThread
extends Thread {
    final RemoteImageTextureManager manager;

    @Override
    public void run() {
        while (!MiukiClient.INSTANCE.isEnabled()) {
            SleepUtil.sleep(50L);
            for (Integer imageSize : RemoteImageTextureManager.getCaches(this.manager).keySet()) {
                ((RemoteImageTextureCache)RemoteImageTextureManager.getCaches(this.manager).get(imageSize)).processPendingDownloads();
            }
        }
    }

    RemoteImageTextureCacheUpdateThread(RemoteImageTextureManager manager) {
        this.manager = manager;
    }
}
