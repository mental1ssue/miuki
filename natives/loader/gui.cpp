// miuki injector window. Dark, animated, one button, one progress bar.
// Press INJECT -> the game is found, the payload is injected, the window waits for the client
// inside the game to confirm it started, then fades out and the process ends.

#define NOMINMAX
#define WIN32_LEAN_AND_MEAN
#include <windows.h>
#include <objbase.h>
#include <objidl.h>

#include <algorithm>
using std::max;
using std::min;

#include <dwmapi.h>
#include <gdiplus.h>

#include <timeapi.h>

#include <atomic>
#include <cmath>
#include <map>
#include <mutex>
#include <string>
#include <thread>
#include <vector>

#include "inject.h"
#include "resource.h"

using namespace Gdiplus;

namespace {

// ---- layout (logical pixels at 96 dpi) -------------------------------------------------
constexpr int WIN_W = 440;
constexpr int WIN_H = 300;
const RectF BAR(36.f, 204.f, 368.f, 8.f);
const RectF BUTTON(36.f, 232.f, 368.f, 44.f);
const RectF CLOSE_BTN(404.f, 12.f, 24.f, 24.f);

// ---- palette ---------------------------------------------------------------------------
const Color COL_BG(255, 14, 14, 19);
const Color COL_PANEL(255, 24, 24, 31);
const Color COL_TEXT(255, 236, 237, 241);
const Color COL_DIM(255, 140, 144, 155);
const Color COL_A(255, 167, 139, 250);  // violet
const Color COL_B(255, 244, 114, 182);  // pink
const Color COL_OK(255, 110, 231, 183);
const Color COL_ERR(255, 248, 113, 113);

enum State { IDLE = 0, RUNNING = 1, DONE = 2, FAILED = 3 };

HWND g_hwnd = nullptr;
float g_scale = 1.f;
std::atomic<int> g_state{IDLE};
std::atomic<float> g_target{0.f};
std::mutex g_textMutex;
std::wstring g_status = L"Ready";
std::wstring g_detail = L"Start Minecraft 1.8.9, then press inject";
float g_shown = 0.f;
float g_hoverBtn = 0.f;
float g_hoverClose = 0.f;
float g_fade = 1.f;
float g_time = 0.f;
float g_pressed = 0.f;
bool g_overBtn = false;
bool g_overClose = false;
ULONGLONG g_doneAt = 0;
ULONG_PTR g_gdiToken = 0;
PrivateFontCollection *g_fonts = nullptr;
const FontFamily *g_family = nullptr;
FontFamily *g_fallback = nullptr;
// Back buffer: a DIB section that GDI+ draws into and BitBlt copies to the window. This is much
// cheaper than Graphics(dc).DrawImage(bitmap) every frame.
HDC g_memDC = nullptr;
HBITMAP g_dib = nullptr;
HBITMAP g_oldBmp = nullptr;
void *g_bits = nullptr;
int g_bw = 0, g_bh = 0;
Bitmap *g_gfxBitmap = nullptr;

// Cached sprites / fonts so the per-frame work is small.
Bitmap *g_blobA = nullptr;
Bitmap *g_blobB = nullptr;
std::map<int, Font *> g_fontCache;
bool g_moving = false;   // the window is being dragged: do not repaint, DWM just moves the surface
bool g_layered = false;  // WS_EX_LAYERED is only added when the closing fade starts

float S(float v) { return v * g_scale; }

RectF scaled(const RectF &r) { return RectF(S(r.X), S(r.Y), S(r.Width), S(r.Height)); }

void setText(const std::wstring &status, const std::wstring &detail) {
    std::lock_guard<std::mutex> lock(g_textMutex);
    g_status = status;
    g_detail = detail;
}

void setDetail(const std::wstring &detail) {
    std::lock_guard<std::mutex> lock(g_textMutex);
    g_detail = detail;
}

// ---- resources -------------------------------------------------------------------------
bool loadResource(int id, const void *&data, DWORD &size) {
    HRSRC found = FindResourceW(nullptr, MAKEINTRESOURCEW(id), MAKEINTRESOURCEW(10));
    if (!found) {
        return false;
    }
    HGLOBAL loaded = LoadResource(nullptr, found);
    if (!loaded) {
        return false;
    }
    data = LockResource(loaded);
    size = SizeofResource(nullptr, found);
    return data && size;
}

void setupFont() {
    const void *data = nullptr;
    DWORD size = 0;
    if (loadResource(IDR_FONT, data, size)) {
        g_fonts = new PrivateFontCollection();
        if (g_fonts->AddMemoryFont(data, (INT)size) == Ok) {
            static FontFamily family[1];
            INT found = 0;
            g_fonts->GetFamilies(1, family, &found);
            if (found > 0) {
                g_family = &family[0];
            }
        }
    }
    if (!g_family) {
        g_fallback = new FontFamily(L"Segoe UI");
        g_family = g_fallback;
    }
}

// ---- drawing helpers ---------------------------------------------------------------------
void roundedPath(GraphicsPath &path, const RectF &r, float radius) {
    float d = min(radius * 2.f, min(r.Width, r.Height));
    path.AddArc(r.X, r.Y, d, d, 180, 90);
    path.AddArc(r.X + r.Width - d, r.Y, d, d, 270, 90);
    path.AddArc(r.X + r.Width - d, r.Y + r.Height - d, d, d, 0, 90);
    path.AddArc(r.X, r.Y + r.Height - d, d, d, 90, 90);
    path.CloseFigure();
}

Color withAlpha(const Color &c, int alpha) { return Color((BYTE)alpha, c.GetR(), c.GetG(), c.GetB()); }

Color mixColor(const Color &a, const Color &b, float t) {
    t = max(0.f, min(1.f, t));
    return Color((BYTE)(a.GetA() + (b.GetA() - a.GetA()) * t), (BYTE)(a.GetR() + (b.GetR() - a.GetR()) * t),
                 (BYTE)(a.GetG() + (b.GetG() - a.GetG()) * t), (BYTE)(a.GetB() + (b.GetB() - a.GetB()) * t));
}

const Font &cachedFont(float px, bool bold) {
    int key = (int)std::lround(px * 10.f) * 2 + (bold ? 1 : 0);
    auto it = g_fontCache.find(key);
    if (it != g_fontCache.end()) {
        return *it->second;
    }
    Font *f = new Font(g_family, px, bold ? FontStyleBold : FontStyleRegular, UnitPixel);
    g_fontCache[key] = f;
    return *f;
}

void drawText(Graphics &g, const std::wstring &text, float x, float y, float size, const Color &color,
              bool bold = false, StringAlignment align = StringAlignmentNear,
              float boxWidth = 0.f) {
    const Font &font = cachedFont(S(size), bold);
    SolidBrush brush(color);
    StringFormat format;
    format.SetAlignment(align);
    format.SetFormatFlags(StringFormatFlagsNoWrap);
    RectF box(x, y, boxWidth > 0.f ? boxWidth : 1000.f, S(size) * 2.f);
    g.DrawString(text.c_str(), -1, &font, box, &format, &brush);
}

// The soft background blobs are rendered once into a sprite; per frame it is only a blit.
Bitmap *makeBlob(float radius, const Color &color, int alpha) {
    int d = (int)std::ceil(radius * 2.f);
    Bitmap *bmp = new Bitmap(d, d, PixelFormat32bppPARGB);
    Graphics g(bmp);
    g.SetSmoothingMode(SmoothingModeAntiAlias);
    g.Clear(Color(0, 0, 0, 0));
    GraphicsPath path;
    path.AddEllipse(0.f, 0.f, (REAL)d, (REAL)d);
    PathGradientBrush brush(&path);
    brush.SetCenterColor(withAlpha(color, alpha));
    Color edge = withAlpha(color, 0);
    INT count = 1;
    brush.SetSurroundColors(&edge, &count);
    g.FillPath(&brush, &path);
    return bmp;
}

void drawBlob(Graphics &g, Bitmap *sprite, float cx, float cy) {
    if (!sprite) {
        return;
    }
    int w = (int)sprite->GetWidth(), h = (int)sprite->GetHeight();
    g.DrawImage(sprite, (INT)std::lround(cx - w / 2.f), (INT)std::lround(cy - h / 2.f), w, h);
}

void paint(Graphics &g, int w, int h) {
    g.SetSmoothingMode(SmoothingModeAntiAlias);
    g.SetTextRenderingHint(TextRenderingHintAntiAliasGridFit);
    g.SetCompositingQuality(CompositingQualityHighSpeed);
    g.SetInterpolationMode(InterpolationModeNearestNeighbor);
    g.SetPixelOffsetMode(PixelOffsetModeHalf);

    // background
    SolidBrush bg(COL_BG);
    g.FillRectangle(&bg, 0, 0, w, h);
    g.SetClip(RectF(0, 0, (REAL)w, (REAL)h));
    float t = g_time;
    if (!g_blobA) {
        g_blobA = makeBlob(S(210.f), COL_A, 70);
        g_blobB = makeBlob(S(200.f), COL_B, 55);
    }
    drawBlob(g, g_blobA, S(60.f + 40.f * std::sin(t * 0.6f)), S(30.f + 20.f * std::cos(t * 0.5f)));
    drawBlob(g, g_blobB, S(400.f + 30.f * std::cos(t * 0.45f)), S(260.f + 20.f * std::sin(t * 0.7f)));

    // thin border
    Pen border(Color(30, 255, 255, 255), 1.f);
    g.DrawRectangle(&border, 0.f, 0.f, (REAL)(w - 1), (REAL)(h - 1));

    // title with gradient
    {
        const Font &font = cachedFont(S(38.f), true);
        RectF titleBox(S(34.f), S(26.f), S(260.f), S(52.f));
        LinearGradientBrush grad(PointF(titleBox.X, titleBox.Y), PointF(titleBox.X + S(150.f), titleBox.Y + S(10.f)),
                                 COL_A, COL_B);
        StringFormat fmt;
        fmt.SetFormatFlags(StringFormatFlagsNoWrap);
        g.DrawString(L"miuki", -1, &font, titleBox, &fmt, &grad);
    }
    drawText(g, L"Minecraft 1.8.9   ·   ESP", S(37.f), S(84.f), 12.f, COL_DIM);

    // close button
    {
        RectF r = scaled(CLOSE_BTN);
        if (g_hoverClose > 0.01f) {
            SolidBrush hb(Color((BYTE)(40 * g_hoverClose), 255, 255, 255));
            GraphicsPath p;
            roundedPath(p, r, S(7.f));
            g.FillPath(&hb, &p);
        }
        Pen x(mixColor(COL_DIM, COL_TEXT, g_hoverClose), S(1.6f));
        float cx = r.X + r.Width / 2.f, cy = r.Y + r.Height / 2.f, d = S(5.f);
        g.DrawLine(&x, cx - d, cy - d, cx + d, cy + d);
        g.DrawLine(&x, cx - d, cy + d, cx + d, cy - d);
    }

    // status
    std::wstring status, detail;
    {
        std::lock_guard<std::mutex> lock(g_textMutex);
        status = g_status;
        detail = g_detail;
    }
    int state = g_state.load();
    Color statusColor = state == FAILED ? COL_ERR : state == DONE ? COL_OK : COL_TEXT;
    drawText(g, status, S(36.f), S(142.f), 15.f, statusColor, true);
    drawText(g, detail, S(36.f), S(166.f), 11.f, COL_DIM);
    wchar_t pct[16];
    swprintf(pct, 16, L"%d%%", (int)std::round(g_shown * 100.f));
    drawText(g, pct, S(36.f), S(176.f), 11.f, COL_DIM, false, StringAlignmentFar, S(368.f));

    // progress bar
    {
        RectF track = scaled(BAR);
        GraphicsPath tp;
        roundedPath(tp, track, track.Height / 2.f);
        SolidBrush tb(COL_PANEL);
        g.FillPath(&tb, &tp);
        float fillW = max(track.Height, track.Width * g_shown);
        if (g_shown > 0.002f) {
            RectF fill(track.X, track.Y, fillW, track.Height);
            Color a = state == FAILED ? COL_ERR : COL_A;
            Color b = state == FAILED ? Color(255, 251, 146, 60) : state == DONE ? COL_OK : COL_B;
            // glow under the fill
            for (int i = 3; i >= 1; i--) {
                RectF gl(fill.X - S(2.f * i), fill.Y - S(2.f * i), fill.Width + S(4.f * i), fill.Height + S(4.f * i));
                GraphicsPath gp;
                roundedPath(gp, gl, gl.Height / 2.f);
                SolidBrush gb(Color((BYTE)(14 + (4 - i) * 4), a.GetR(), a.GetG(), a.GetB()));
                g.FillPath(&gb, &gp);
            }
            GraphicsPath fp;
            roundedPath(fp, fill, fill.Height / 2.f);
            LinearGradientBrush fb(PointF(track.X, 0.f), PointF(track.X + track.Width, 0.f), a, b);
            g.FillPath(&fb, &fp);
            if (state == RUNNING) {
                GraphicsState saved = g.Save();
                g.SetClip(&fp);
                float band = S(70.f);
                float pos = std::fmod(g_time * S(220.f), fillW + band * 2.f) - band;
                LinearGradientBrush sb(PointF(fill.X + pos, 0.f), PointF(fill.X + pos + band, 0.f),
                                       Color(0, 255, 255, 255), Color(110, 255, 255, 255));
                g.FillRectangle(&sb, fill.X + pos, fill.Y, band, fill.Height);
                g.Restore(saved);
            }
        }
    }

    // button
    {
        RectF r = scaled(BUTTON);
        bool active = state == IDLE || state == FAILED;
        float lift = active ? g_hoverBtn : 0.f;
        float press = active ? g_pressed : 0.f;
        r.Y += S(1.5f) * press;
        if (active) {
            for (int i = 4; i >= 1; i--) {
                RectF gl(r.X - S(3.f * i), r.Y - S(3.f * i) + S(3.f), r.Width + S(6.f * i), r.Height + S(6.f * i));
                GraphicsPath gp;
                roundedPath(gp, gl, S(12.f + 3.f * i));
                SolidBrush gb(Color((BYTE)((9 + 7 * lift) * (5 - i) / 2), COL_A.GetR(), COL_A.GetG(), COL_A.GetB()));
                g.FillPath(&gb, &gp);
            }
        }
        GraphicsPath bp;
        roundedPath(bp, r, S(12.f));
        if (active) {
            Color a = mixColor(COL_A, Color(255, 200, 180, 255), lift * 0.35f);
            Color b = mixColor(COL_B, Color(255, 255, 170, 215), lift * 0.35f);
            LinearGradientBrush bb(PointF(r.X, r.Y), PointF(r.X + r.Width, r.Y + r.Height), a, b);
            g.FillPath(&bb, &bp);
        } else {
            SolidBrush bb(state == DONE ? Color(255, 38, 70, 58) : COL_PANEL);
            g.FillPath(&bb, &bp);
        }
        const wchar_t *label = state == IDLE ? L"INJECT" : state == FAILED ? L"RETRY"
                               : state == DONE ? L"DONE" : L"INJECTING...";
        Color labelColor = active ? Color(255, 20, 14, 30) : COL_DIM;
        if (state == DONE) {
            labelColor = COL_OK;
        }
        drawText(g, label, r.X, r.Y + (r.Height - S(17.f)) / 2.f - S(1.f), 15.f, labelColor, true,
                 StringAlignmentCenter, r.Width);
    }
}

void ensureBackbuffer(HDC dc, int w, int h) {
    if (g_dib && g_bw == w && g_bh == h) {
        return;
    }
    delete g_gfxBitmap;
    g_gfxBitmap = nullptr;
    if (g_dib) {
        SelectObject(g_memDC, g_oldBmp);
        DeleteObject(g_dib);
        g_dib = nullptr;
    }
    if (!g_memDC) {
        g_memDC = CreateCompatibleDC(dc);
    }
    BITMAPINFO bi = {};
    bi.bmiHeader.biSize = sizeof(BITMAPINFOHEADER);
    bi.bmiHeader.biWidth = w;
    bi.bmiHeader.biHeight = -h;  // top-down
    bi.bmiHeader.biPlanes = 1;
    bi.bmiHeader.biBitCount = 32;
    bi.bmiHeader.biCompression = BI_RGB;
    g_dib = CreateDIBSection(g_memDC, &bi, DIB_RGB_COLORS, &g_bits, nullptr, 0);
    g_oldBmp = (HBITMAP)SelectObject(g_memDC, g_dib);
    g_gfxBitmap = new Bitmap(w, h, w * 4, PixelFormat32bppPARGB, (BYTE *)g_bits);
    g_bw = w;
    g_bh = h;
}

void render(HDC dc, int w, int h) {
    ensureBackbuffer(dc, w, h);
    {
        Graphics mem(g_gfxBitmap);
        paint(mem, w, h);
    }
    BitBlt(dc, 0, 0, w, h, g_memDC, 0, 0, SRCCOPY);
}

void freeCaches() {
    delete g_gfxBitmap;
    g_gfxBitmap = nullptr;
    if (g_dib) {
        SelectObject(g_memDC, g_oldBmp);
        DeleteObject(g_dib);
        g_dib = nullptr;
    }
    if (g_memDC) {
        DeleteDC(g_memDC);
        g_memDC = nullptr;
    }
    delete g_blobA;
    delete g_blobB;
    g_blobA = g_blobB = nullptr;
    for (auto &kv : g_fontCache) {
        delete kv.second;
    }
    g_fontCache.clear();
}

// ---- worker -----------------------------------------------------------------------------
std::wstring tempLogPath() {
    wchar_t dir[MAX_PATH];
    if (!GetTempPathW(MAX_PATH, dir)) {
        return L"";
    }
    return std::wstring(dir) + L"miuki-native.log";
}

long long logSize() {
    WIN32_FILE_ATTRIBUTE_DATA data;
    if (!GetFileAttributesExW(tempLogPath().c_str(), GetFileExInfoStandard, &data)) {
        return 0;
    }
    return ((long long)data.nFileSizeHigh << 32) | data.nFileSizeLow;
}

std::string readLogFrom(long long offset) {
    HANDLE file = CreateFileW(tempLogPath().c_str(), GENERIC_READ,
                              FILE_SHARE_READ | FILE_SHARE_WRITE | FILE_SHARE_DELETE, nullptr, OPEN_EXISTING,
                              FILE_ATTRIBUTE_NORMAL, nullptr);
    if (file == INVALID_HANDLE_VALUE) {
        return "";
    }
    LARGE_INTEGER pos;
    pos.QuadPart = offset;
    SetFilePointerEx(file, pos, nullptr, FILE_BEGIN);
    std::string out;
    char buffer[8192];
    DWORD read = 0;
    while (ReadFile(file, buffer, sizeof(buffer), &read, nullptr) && read > 0) {
        out.append(buffer, read);
        if (out.size() > (1u << 22)) {
            break;
        }
    }
    CloseHandle(file);
    return out;
}

void fail(const std::wstring &status, const std::wstring &detail) {
    setText(status, detail);
    g_state = FAILED;
}

void worker() {
    g_target = 0.06f;
    setText(L"Looking for Minecraft...", L"Scanning running Java processes");
    Sleep(450);

    DWORD pid = 0;
    std::wstring launcher;
    if (!findTarget(pid, launcher)) {
        fail(L"Minecraft not found", L"Start Minecraft 1.8.9 (Forge, Lunar or Badlion) and press retry");
        return;
    }
    g_target = 0.24f;
    setText(L"Found Minecraft", L"Launcher: " + launcher + L"   ·   pid " + std::to_wstring(pid));
    Sleep(550);

    const void *dll = nullptr;
    DWORD dllSize = 0;
    if (!loadResource(IDR_PAYLOAD, dll, dllSize)) {
        fail(L"Payload missing", L"This build of the injector has no client inside");
        return;
    }
    g_target = 0.40f;
    setText(L"Preparing payload...", L"Unpacking the client");
    Sleep(450);

    g_target = 0.55f;
    setText(L"Injecting...", L"Attaching to the game");
    long long offset = logSize();
    std::wstring lastError;
    Logger logger = [&](const std::wstring &line) {
        lastError = line;
        setDetail(line);
    };
    Logger debug = [](const std::wstring &) {};
    if (!runInjection(dll, dllSize, nullptr, 0, pid, logger, debug)) {
        fail(L"Injection failed", lastError.empty() ? L"See miuki-native.log in your temp folder" : lastError);
        return;
    }

    g_target = 0.72f;
    setText(L"Starting miuki...", L"Waiting for the client inside the game");
    ULONGLONG start = GetTickCount64();
    while (GetTickCount64() - start < 45000ULL) {
        std::string text = readLogFrom(offset);
        if (text.find("client ready") != std::string::npos
            || text.find("already installed") != std::string::npos) {
            g_target = 1.f;
            setText(L"Injected", L"The menu is open in Minecraft");
            g_doneAt = GetTickCount64();
            g_state = DONE;
            return;
        }
        if (text.find("client failed to start") != std::string::npos
            || text.find("install failed") != std::string::npos) {
            fail(L"The client did not start", L"See miuki-native.log in your temp folder");
            return;
        }
        float elapsed = (GetTickCount64() - start) / 45000.f;
        g_target = 0.72f + 0.24f * (1.f - std::exp(-elapsed * 6.f));
        Sleep(120);
    }
    fail(L"No confirmation from the game", L"Injected, but the client did not answer - see miuki-native.log");
}

void begin() {
    int s = g_state.load();
    if (s != IDLE && s != FAILED) {
        return;
    }
    g_state = RUNNING;
    g_shown = 0.f;
    g_target = 0.f;
    std::thread(worker).detach();
}

// ---- window -----------------------------------------------------------------------------
bool inRect(const RectF &logical, int px, int py) {
    RectF r = scaled(logical);
    return px >= r.X && px <= r.X + r.Width && py >= r.Y && py <= r.Y + r.Height;
}

void tick() {
    static ULONGLONG last = GetTickCount64();
    ULONGLONG now = GetTickCount64();
    float dt = min(0.05f, (now - last) / 1000.f);
    last = now;
    g_time += dt;
    float k = 1.f - std::exp(-dt * 14.f);
    g_hoverBtn += ((g_overBtn ? 1.f : 0.f) - g_hoverBtn) * k;
    g_hoverClose += ((g_overClose ? 1.f : 0.f) - g_hoverClose) * k;
    g_pressed += ((GetKeyState(VK_LBUTTON) < 0 && g_overBtn ? 1.f : 0.f) - g_pressed) * k;

    float target = g_target.load();
    float follow = 1.f - std::exp(-dt * 5.f);
    g_shown += (target - g_shown) * follow;
    if (g_shown > target) {
        g_shown = target;
    }

    if (g_state.load() == DONE) {
        if (g_shown > 0.995f && now - g_doneAt > 1100ULL) {
            g_fade -= dt * 3.2f;
            if (g_fade <= 0.f) {
                DestroyWindow(g_hwnd);
                return;
            }
            if (!g_layered) {
                SetWindowLongPtrW(g_hwnd, GWL_EXSTYLE, GetWindowLongPtrW(g_hwnd, GWL_EXSTYLE) | WS_EX_LAYERED);
                g_layered = true;
            }
            SetLayeredWindowAttributes(g_hwnd, 0, (BYTE)(std::max(0.f, g_fade) * 255.f), LWA_ALPHA);
        }
    }
    // While the user drags the window nothing is repainted: DWM moves the finished surface for free,
    // which is what makes the drag smooth. Painting resumes when the move loop ends.
    if (!g_moving) {
        InvalidateRect(g_hwnd, nullptr, FALSE);
    }
}

LRESULT CALLBACK proc(HWND hwnd, UINT msg, WPARAM wp, LPARAM lp) {
    switch (msg) {
        case WM_CREATE:
            SetTimer(hwnd, 1, 16, nullptr);
            return 0;
        case WM_TIMER:
            tick();
            return 0;
        case WM_ERASEBKGND:
            return 1;
        case WM_ENTERSIZEMOVE:
            g_moving = true;
            return 0;
        case WM_EXITSIZEMOVE:
            g_moving = false;
            InvalidateRect(hwnd, nullptr, FALSE);
            return 0;
        case WM_PAINT: {
            PAINTSTRUCT ps;
            HDC dc = BeginPaint(hwnd, &ps);
            RECT rc;
            GetClientRect(hwnd, &rc);
            render(dc, rc.right - rc.left, rc.bottom - rc.top);
            EndPaint(hwnd, &ps);
            return 0;
        }
        case WM_NCHITTEST: {
            POINT p = {(short)LOWORD(lp), (short)HIWORD(lp)};
            ScreenToClient(hwnd, &p);
            if (inRect(BUTTON, p.x, p.y) || inRect(CLOSE_BTN, p.x, p.y)) {
                return HTCLIENT;
            }
            return HTCAPTION;
        }
        case WM_MOUSEMOVE: {
            int x = (short)LOWORD(lp), y = (short)HIWORD(lp);
            g_overBtn = inRect(BUTTON, x, y);
            g_overClose = inRect(CLOSE_BTN, x, y);
            TRACKMOUSEEVENT t = {sizeof(t), TME_LEAVE, hwnd, 0};
            TrackMouseEvent(&t);
            SetCursor(LoadCursor(nullptr, (g_overBtn || g_overClose) ? IDC_HAND : IDC_ARROW));
            return 0;
        }
        case WM_MOUSELEAVE:
            g_overBtn = g_overClose = false;
            return 0;
        case WM_LBUTTONUP: {
            int x = (short)LOWORD(lp), y = (short)HIWORD(lp);
            if (inRect(CLOSE_BTN, x, y)) {
                DestroyWindow(hwnd);
            } else if (inRect(BUTTON, x, y)) {
                begin();
            }
            return 0;
        }
        case WM_KEYDOWN:
            if (wp == VK_ESCAPE) {
                DestroyWindow(hwnd);
            } else if (wp == VK_RETURN) {
                begin();
            }
            return 0;
        case WM_DESTROY:
            KillTimer(hwnd, 1);
            PostQuitMessage(0);
            return 0;
    }
    return DefWindowProcW(hwnd, msg, wp, lp);
}

}  // namespace

int WINAPI wWinMain(HINSTANCE instance, HINSTANCE, PWSTR, int) {
    SetProcessDPIAware();
    timeBeginPeriod(1);  // WM_TIMER otherwise ticks at ~15.6 ms steps and the animation stutters
    HDC screen = GetDC(nullptr);
    g_scale = GetDeviceCaps(screen, LOGPIXELSX) / 96.f;
    ReleaseDC(nullptr, screen);

    GdiplusStartupInput input;
    GdiplusStartup(&g_gdiToken, &input, nullptr);
    setupFont();

    WNDCLASSEXW cls = {sizeof(cls)};
    cls.lpfnWndProc = proc;
    cls.hInstance = instance;
    cls.hCursor = LoadCursor(nullptr, IDC_ARROW);
    cls.lpszClassName = L"MiukiInjector";
    cls.hIcon = LoadIcon(instance, MAKEINTRESOURCE(IDI_APP));
    RegisterClassExW(&cls);

    int w = (int)S((float)WIN_W), h = (int)S((float)WIN_H);
    int x = (GetSystemMetrics(SM_CXSCREEN) - w) / 2;
    int y = (GetSystemMetrics(SM_CYSCREEN) - h) / 2;
    g_hwnd = CreateWindowExW(WS_EX_APPWINDOW, cls.lpszClassName, L"miuki", WS_POPUP, x, y, w, h,
                             nullptr, nullptr, instance, nullptr);
    if (!g_hwnd) {
        return 1;
    }
    int corner = 2;  // DWMWCP_ROUND on Windows 11; ignored elsewhere
    DwmSetWindowAttribute(g_hwnd, 33, &corner, sizeof(corner));
    BOOL dark = TRUE;
    DwmSetWindowAttribute(g_hwnd, 20, &dark, sizeof(dark));
    ShowWindow(g_hwnd, SW_SHOW);
    SetForegroundWindow(g_hwnd);

    MSG msg;
    while (GetMessageW(&msg, nullptr, 0, 0) > 0) {
        TranslateMessage(&msg);
        DispatchMessageW(&msg);
    }
    freeCaches();
    GdiplusShutdown(g_gdiToken);
    timeEndPeriod(1);
    return 0;
}
