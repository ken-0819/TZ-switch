package com.tzswitch.zone;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ArgbEvaluator;
import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.Dialog;
import android.app.StatusBarManager;
import android.content.BroadcastReceiver;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.IntentFilter;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Insets;
import android.graphics.LinearGradient;
import android.graphics.Shader;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.DisplayMetrics;
import android.util.Property;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewParent;
import android.view.ViewPropertyAnimator;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.Interpolator;
import android.view.animation.OvershootInterpolator;
import android.view.animation.PathInterpolator;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import com.tzswitch.zone.AccentPicker;
import com.tzswitch.zone.IpLocator;
import com.tzswitch.zone.TzBackend;
import com.tzswitch.zone.TzStore;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import java.util.TreeMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import rikka.shizuku.Shizuku;
import rikka.shizuku.ShizukuProvider;

/* loaded from: classes.dex */
public class MainActivity extends Activity {
    private static final float DIALOG_W = 0.92f;
    private static final long DUR_BASE = 200;
    private static final long DUR_FAST = 140;
    private static final long DUR_SLOW = 260;
    private static final int REQ_NOTIF = 1442;
    private static final int REQ_PERMISSION = 1441;
    private int C_ACCENT;
    private int C_ACCENT2;
    private int C_BG_BOTTOM;
    private int C_BG_TOP;
    private int C_CARD;
    private int C_CARD_ACTIVE;
    private int C_ERR;
    private int C_INSET;
    private int C_OK;
    private int C_SOFT_FILL;
    private int C_SOFT_STROKE;
    private int C_STROKE;
    private int C_SUB;
    private int C_TEXT;
    private int C_WARN;
    private String activeCardZone;
    private LinearLayout autoCard;
    private boolean backendOnboardingShowing;
    private TextView backendStatusView;
    private View bannerBox;
    private TextView bannerClose;
    private int bannerColor;
    private int bannerCountdown;
    private int bannerH;
    private int bannerSeq;
    private ObjectAnimator bannerShake;
    private boolean busy;
    private FrameLayout capsule;
    private SimpleDateFormat clockFmt;
    private SimpleDateFormat dateFmt;
    private String dateFmtLang;
    private ValueAnimator detectTimerAnim;
    private LinearLayout diagBox;
    private boolean diagPending;
    private TextView diagSummary;
    private View dragCard;
    private float dragLastRawY;
    private boolean dragScrollRunning;
    private float dragStartRaw;
    private boolean freeze;
    private ValueAnimator headerAnim;
    private FrameLayout headerArea;
    private TextView ipCheckButton;
    private boolean ipChecking;
    private TextView ipResultValue;
    private long lastAutoSwitch;
    private String lastZone;
    private DragListBox listBox;
    private LiquidNavIndicator navIndicator;
    private View navBar;
    private float uiScale = 1.0f;
    private View topFade;
    private View bottomFade;
    private ValueAnimator navLiftAnim;
    private boolean navLifted;
    private boolean orderAnimating;
    private FrameLayout pageHost;
    private int pageSeq;
    private int rebuildSeq;
    private boolean rootChecking;
    private Boolean rootReady;
    private View rootView;
    private ScrollView scrollView;
    private long selfChangedAt;
    private String selfChangedZone;
    private ScrollView settingsScroll;
    private View statusDot;
    private ValueAnimator tabColorAnim;
    private int tabIndex;
    private ScrollView timeScroll;
    private View titleGroup;
    private int titleNaturalH;
    private TextView tvAction;
    private TextView tvAdd;
    private TextView tvAutoInfo;
    private TextView tvAutoZone;
    private TextView tvBanner;
    private TextView tvBannerCount;
    private TextView tvClockBig;
    private TextView tvCurrentCity;
    private TextView tvCurrentZone;
    private TextView tvDate;
    private TextView tvHint;
    private TextView tvListTitle;
    private TextView tvPrevZone;
    private TextView tvRestorePill;
    private TextView tvSameOffset;
    private TextView tvStatus;
    private TextView[] tvTabs;
    private TextView tvTitleSub;
    private static final Interpolator EASE = new PathInterpolator(0.2f, 0.0f, 0.0f, 1.0f);
    private static final Interpolator SPRING = new OvershootInterpolator(1.35f);
    private static final String[] ACCENT_NAME = {"青绿", "蓝", "天蓝", "紫", "橙", "粉", "玫红", "金"};
    private static final int[] ACCENT_DARK = {-10556716, -10443270, -14494738, -5796870, -290244, -757066, -298619, -278748};
    private static final int[] ACCENT_LIGHT = {-16411031, -14326805, -16215630, -8635667, -1419252, -2414729, -2024120, -2525434};
    private static final String VERSION = "1.4.2";
    private static final String[][] CHANGELOG = {new String[]{VERSION, "IP 自动定位升级为多源并发多数决投票（接入 ipwho.is / ip.sb / ipinfo / geojs / ipquery 等 7 源交叉验证），修复广播 IP 被单一数据库误判导致定位偏移的问题，移除异常接口并新增出口 IP 缓存降频防限流"}, new String[]{"1.4.1", "自动适配不同机型的界面尺寸（按屏幕短边整体缩放布局，字号仍完全跟随系统设置，无设置开关）；修复「权限自检」闪退"}, new String[]{"1.4.0", "动效与功能大升级：新增下拉控制中心快捷磁贴、跨时区时间换算滑块、临时切换定时自动恢复、切换历史与一键回退、配置 JSON 备份恢复与地区卡片相对时差标签，常用上限提升至 12 个；新增自动回退权限模式与通知栏上下双向切换；优化卡片按压回弹、激活态渐变、单卡增删平滑过渡、拖拽边缘连续滚屏与跟随系统深浅色实时联动，并补齐全部 6 种语言适配"}, new String[]{"1.3.9", "设置新增「默认城市」与「时区列表」：默认城市可按 UTC配置并覆盖自动检测锁，时区列表按 UTC从早到晚排列；自动检测也会优先落到同区默认城市"}, new String[]{"1.3.8", "回退到无 VPN 的两页版本；修复底部导航滑块与放大动画越出胶囊的问题"}, new String[]{"1.3.7", "恢复底部胶囊本体；让导航覆盖在页面之上，去掉胶囊外那条灰底涂层，滚动内容可从胶囊后面经过"}, new String[]{"1.3.6", "底部切页栏去掉绿色胶囊外面的灰底与描边，只保留绿色指示块和文字，页面内容可以直接透出"}, new String[]{"1.3.5", "点击「通知栏常驻」开关时不再重建整页，消除切换瞬间的闪屏"}, new String[]{"1.3.4", "外观模式的三个按钮去掉未选中项底色，选中项只保留淡主题色底、去掉描边，减少割裂感"}, new String[]{"1.3.3", "运行模式引导补上模式名称与说明文字；Root 换为 Material 扳手图标，Shizuku 换为官方应用图标"}, new String[]{"1.3.2", "外观模式改为浅色 / 深色 / 跟随系统三个按钮；首次运行模式引导改为左右双卡，左上角加 Root 扳手与 Shizuku 水滴图标"}, new String[]{"1.3.1", "设置里的「诊断」改名为「运行」，运行模式选择直接并入该组"}, new String[]{"1.3.0", "首次启动增加运行模式引导，Root / Shizuku二选一；设置页可直接切换；完善 Root 通道（su检测、cmd alarm + setprop兜底）"}, new String[]{"1.2.20", "修复关闭「定时检测」时检测间隔区域收起动画跳变的问题；改为高度、透明度和边距同步渐变"}, new String[]{"1.2.19", "去掉长按；手指一放到绿色模块上就立即播放 180ms 放大动画，松手回弹"}, new String[]{"1.2.18", "绿色模块颜色调浅、透明度降到约 50%；长按放大后不再检测手指是否离开模块"}, new String[]{"1.2.17", "只有手指按在绿色模块上才允许长按放大；绿色模块改为统一主题色，去掉顶部高光、渐变和白色描边"}, new String[]{"1.2.16", "去掉背景抠图；绿色指示块改为纯半透明主题色玻璃层，用柔化边缘、半透明填充和顶部高光表现模糊质感"}, new String[]{"1.2.15", "模糊玻璃改用 BitmapShader 在圆角内着色，修复放大时出现矩形底的问题；保留 180ms 放大动画"}, new String[]{"1.2.14", "绿色指示块新增 180ms 放大动画；模糊玻璃改为软件圆角蒙版，不再出现矩形底色或被硬裁的边"}, new String[]{"1.2.13", "绿色指示块改为自绘圆角图层，不再用轮廓裁剪；长按触发缩短到 250ms，放大时背后的胶囊边框会以模糊形式透出"}, new String[]{"1.2.12", "绿色指示块改为长按才放大，普通点按不再放大；放大时抓取并模糊它背后的页面，做出液态玻璃效果"}, new String[]{"1.2.11", "底部导航胶囊改为左右收窄、上下加高；关闭胶囊自身的轮廓裁切，绿色指示块放大后不再被圆角或页面层盖住"}, new String[]{"1.2.10", "底部导航胶囊整体缩短；绿色指示块放大到 1.36 倍，并允许绘制到页面层之上，不再被裁切遮挡"}, new String[]{"1.2.9", "底部切页的绿色指示块按下或拖动时放大，并越出胶囊边框；开关滑块恢复为原来的过渡，不再整体缩放"}, new String[]{"1.2.8", "滑块抬起后保持约 140ms 再回弹，快速点按也能看到放大；设置生效延后到动画之后"}, new String[]{"1.2.7", "修复滑块抬起动画被页面重建打断的问题：按下立即放大，动画结束后设置才生效"}, new String[]{"1.2.6", "滑块放大时允许越出卡片边框，不再被父容器裁切；点击整行也会触发滑块抬起与回弹"}, new String[]{"1.2.5", "滑块按下时放大抬起，拖动超过阈值时震动一次，松手回弹；拖动与切换只震一次，不重复"}, new String[]{"1.2.4", "深色模式、自动检测、通知栏等滑块开关切换时新增一次震动反馈；受「震动反馈」总开关控制"}, new String[]{"1.2.3", "自动检测锁定红条的震动改为普通震动，只触发一次"}, new String[]{"1.2.2", "切换、添加、移除时区以及自动检测锁定红条都会给出震动反馈；全部受「震动反馈」开关控制，关闭后这些震动一并取消"}, new String[]{"1.2.0", "「视觉效果」新增震动反馈开关，默认开启；关闭后点击、切换与时区切换等操作不再震动"}, new String[]{"1.1.2", "检测完成后结果文字改用新的成功色，并同步刷新为最新地区与时间；「立即检测」按钮恢复可用"}, new String[]{"1.1.1", "检测结果行改为内嵌「立即检测」按钮；点击后按钮立即显示「检测中」并给出按压缩放与触感反馈，检测完成后自动恢复"}, new String[]{"1.1.0", "新增四种检测触发方式：定时、网络变化、流量变化、VPN变化，可多选并存；检测间隔移入检测方式并新增 30 / 60 秒；优化弹窗展开与勾选动效，清理重复缓动对象和未使用代码"}, new String[]{"1.0.0", "正式版：动效整体重做（标题与提示条同步过渡、页面切换更顺、拖动自动滚屏、弹窗统一滑入），并修复时区写入校验、通知栏时钟刷新、主题切换后列表跳动等多处问题"}, new String[]{"3.22", "图标回退为之前的样子，后续不再改动图标"}, new String[]{"3.21", "应用图标与通知图标改为地球加箭头，和时钟彻底区分开"}, new String[]{"3.20", "通知小图标改为粗圆环加短指针，和桌面图标同构"}, new String[]{"3.19", "通知小图标改为与桌面图标同构的表盘剪影（圆环加两根指针）"}, new String[]{"3.18", "初始不再预置台北与东京；列表为空时显示提示；权限自检从系统页面返回后自动重检"}, new String[]{"3.17", "通知恢复为原来的时钟图标，取消自定义大图标"}, new String[]{"3.16", "去掉通知里重复的小图标，只保留左侧应用图标"}, new String[]{"3.15", "通知的左侧图标改用完整的应用图标，不再使用小尺寸单色图标"}, new String[]{"3.14", "通知改用自带表盘大图标（不再受系统图标缓存影响），并提升通知重要级别避免被国产 ROM 折叠"}, new String[]{"3.13", "通知栏图标改为与桌面图标一致的简约表盘（圆环 + 两根指针）"}, new String[]{"3.12", "统一二级菜单：所有弹窗同一宽度与遮罩，检测间隔补齐关闭按钮并收紧行距"}, new String[]{"3.11", "动画统一优化：提示条淡入上移、页面切换带方向感、列表逐项淡入、所有弹窗缩放进出场"}, new String[]{"3.10", "应用图标改为简约风格：深色底上的单色表盘，去掉多余配色"}, new String[]{"3.9", "按 IP检测间隔可调：0.5 / 1 / 2 / 3 / 5 / 10 秒六档，默认 2 秒"}, new String[]{"3.8", "新增通知栏常驻（可直接切到下一个地区）；系统时区被外部修改时给出提示；切换失败时列出每条通道的具体原因"}, new String[]{"3.7", "新增跨日与夏令时标记、首次引导、权限自检、崩溃日志与系统时区设置入口；适配系统字体放大"}, new String[]{"3.6", "修复日语标题被遮挡；标题改为从左上角放大；列表标题单行不再挤压；有消息时标题适度缩小并紧贴提示条"}, new String[]{"3.4", "日语标题改短，并修复标题区占位回收"}, new String[]{"3.3", "标题缩小时同步收回占位高度，下方模块不再留白"}, new String[]{"3.2", "阿拉伯语界面固定从左到右排版，补齐搜索提示等漏译文案"}, new String[]{"3.1", "语言改为二级菜单，新增日本語 / العربية / Español，共 6 种界面语言"}, new String[]{"3.0", "设置页新增语言：界面支持简体中文 / 繁體中文 / English，切换后立即生效"}, new String[]{"2.9", "新增按 IP定位：后台每 2 秒检测并自动切换时区；自动时区独立成模块不占地区名额；开启时锁定手动切换并红条抖动提示"}, new String[]{"2.8", "底部导航支持左右拖动切换；首次进入自动弹出最近一次更新内容"}, new String[]{"2.7", "主题色支持自定义：色板左侧彩虹加号可自选任意颜色，减号一键恢复默认"}, new String[]{"2.6", "主题色可自选：深色默认青绿、浅色默认蓝，共 8 种配色"}, new String[]{"2.5", "标题放大占满上方标题区，有消息时等比缩小让位"}, new String[]{"2.4", "大标题折叠：有消息时标题平滑缩小，给提示让出空间"}, new String[]{"2.3", "标题区固定高度，提示条不再挤压内容；添加按钮移至地区列表旁"}, new String[]{"2.2", "提示条移至顶部并显示倒计时；修复拖到列表末尾无法换位"}, new String[]{"2.1", "拖动排序限位在列表内，松手平滑落位"}, new String[]{"2.0", "底部胶囊导航；独立设置页；深色 / 浅色主题"}, new String[]{"1.6", "新增多地区管理，最多 8 个，可增删与拖动排序"}, new String[]{"1.2", "添加地区与删除确认面板重做，风格统一"}, new String[]{"1.1", "切换改由 Shizuku 以 shell 身份下发"}, new String[]{"1.0", "首个正式版：台北 / 东京一键切换系统底层时区"}};
    private boolean dark = true;
    private int accentDarkIndex = 0;
    private int accentLightIndex = 1;
    private int customDark = 0;
    private int customLight = 0;
    private int lastNotifAccent = 0;
    private final Handler ui = new Handler(Looper.getMainLooper());
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final List<String> zones = new ArrayList();
    private final List<View> cardViews = new ArrayList();
    private final List<TextView> timeViews = new ArrayList();
    private final List<TextView> badgeViews = new ArrayList();
    private final List<TextView> relViews = new ArrayList();
    private final List<TextView> dayViews = new ArrayList();
    private final List<TextView> dstViews = new ArrayList();
    private final Map<String, SimpleDateFormat> fmtCache = new HashMap();
    private final Map<String, TimeZone> tzCache = new HashMap();
    private final Map<View, Integer> makeWayTargets = new HashMap();
    private final Map<View, ValueAnimator> cardColorAnims = new HashMap();
    private int dragIndex = -1;
    private int dragHover = -1;
    private final Runnable bannerTick = new Runnable() { // from class: com.tzswitch.zone.MainActivity.1
        @Override // java.lang.Runnable
        public void run() {
            if (MainActivity.this.bannerBox == null) {
                return;
            }
            MainActivity.access$110(MainActivity.this);
            int i = MainActivity.this.bannerCountdown;
            MainActivity mainActivity = MainActivity.this;
            if (i <= 0) {
                mainActivity.hideBanner();
                return;
            }
            if (mainActivity.tvBannerCount != null) {
                MainActivity mainActivity2 = MainActivity.this;
                mainActivity2.setTr(mainActivity2.tvBannerCount, String.valueOf(MainActivity.this.bannerCountdown));
            }
            MainActivity.this.ui.postDelayed(this, 1000L);
        }
    };
    private final Runnable ticker = new Runnable() { // from class: com.tzswitch.zone.MainActivity.2
        @Override // java.lang.Runnable
        public void run() {
            MainActivity.this.refreshClocks();
            MainActivity.this.refreshRestorePill();
            MainActivity.this.ui.postDelayed(this, 1000L);
        }
    };
    private final Runnable dragScrollLoop = new Runnable() { // from class: com.tzswitch.zone.MainActivity.3
        @Override // java.lang.Runnable
        public void run() {
            if (!MainActivity.this.dragScrollRunning || MainActivity.this.dragCard == null || MainActivity.this.scrollView == null) {
                MainActivity.this.dragScrollRunning = false;
                return;
            }
            MainActivity mainActivity = MainActivity.this;
            int iDragScrollStep = mainActivity.dragScrollStep(mainActivity.dragLastRawY);
            MainActivity mainActivity2 = MainActivity.this;
            if (iDragScrollStep == 0) {
                mainActivity2.dragScrollRunning = false;
                return;
            }
            int scrollY = mainActivity2.scrollView.getScrollY();
            MainActivity.this.scrollView.scrollBy(0, iDragScrollStep);
            int scrollY2 = MainActivity.this.scrollView.getScrollY() - scrollY;
            MainActivity mainActivity3 = MainActivity.this;
            if (scrollY2 == 0) {
                mainActivity3.dragScrollRunning = false;
                return;
            }
            MainActivity.access$1324(mainActivity3, scrollY2);
            MainActivity mainActivity4 = MainActivity.this;
            float fClampDragDy = mainActivity4.clampDragDy(mainActivity4.dragLastRawY - MainActivity.this.dragStartRaw);
            MainActivity.this.dragCard.setTranslationY(fClampDragDy);
            MainActivity.this.updateDragHover(fClampDragDy);
            MainActivity.this.scrollView.postOnAnimation(this);
        }
    };
    private final BroadcastReceiver tzReceiver = new BroadcastReceiver() { // from class: com.tzswitch.zone.MainActivity.4
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            String str = MainActivity.this.lastZone;
            String systemZone = TzBackend.readSystemZone();
            boolean z = false;
            boolean z2 = MainActivity.this.selfChangedZone != null && systemZone != null && systemZone.equals(MainActivity.this.selfChangedZone) && System.currentTimeMillis() - MainActivity.this.selfChangedAt < 5000;
            if (TzStore.ipAuto(MainActivity.this) && systemZone != null && systemZone.equals(TzStore.ipZone(MainActivity.this))) {
                z = true;
            }
            MainActivity.this.refreshClocks();
            MainActivity.this.refreshCurrentCard(true);
            MainActivity.this.refreshHighlight(true);
            MainActivity.this.refreshAutoCard();
            if (z2 || z || systemZone == null || systemZone.length() <= 0 || str == null || systemZone.equals(str)) {
                return;
            }
            MainActivity.this.showBanner(true, "系统时区已被外部修改为 " + TzCatalog.name(systemZone) + " · " + systemZone, MainActivity.this.C_WARN);
        }
    };
    private final Shizuku.OnRequestPermissionResultListener permListener = new Shizuku.OnRequestPermissionResultListener() { // from class: com.tzswitch.zone.MainActivity.5
        @Override // rikka.shizuku.Shizuku.OnRequestPermissionResultListener
        public void onRequestPermissionResult(int i, final int i2) {
            if (i != MainActivity.REQ_PERMISSION) {
                return;
            }
            MainActivity.this.ui.post(new Runnable() { // from class: com.tzswitch.zone.MainActivity.5.1
                @Override // java.lang.Runnable
                public void run() {
                    String str;
                    MainActivity.this.refreshStatus();
                    boolean z = i2 == 0;
                    MainActivity mainActivity = MainActivity.this;
                    if (z) {
                        str = "已获得 Shizuku 授权，可以切换时区了";
                    } else {
                        str = "Shizuku 授权被拒绝";
                    }
                    MainActivity mainActivity2 = MainActivity.this;
                    mainActivity.showBanner(true, str, z ? mainActivity2.C_ACCENT : mainActivity2.C_ERR);
                }
            });
        }
    };

    private interface OnCheckedChange {
        void onCheckedChanged(boolean z);
    }

    private interface TimeScrubberListener {
        void onMinutesChanged(int i, boolean z);
    }

    static /* synthetic */ int access$110(MainActivity mainActivity) {
        int i = mainActivity.bannerCountdown;
        mainActivity.bannerCountdown = i - 1;
        return i;
    }

    static /* synthetic */ float access$1324(MainActivity mainActivity, float f) {
        float f2 = mainActivity.dragStartRaw - f;
        mainActivity.dragStartRaw = f2;
        return f2;
    }

    private void applyPalette() {
        boolean z = this.dark;
        if (z) {
            this.C_BG_TOP = -16249576;
            this.C_BG_BOTTOM = -15524298;
            this.C_CARD = -15392710;
            this.C_STROKE = -14273456;
            this.C_TEXT = -1445894;
            this.C_SUB = -7627852;
            this.C_WARN = -278748;
            this.C_ERR = -495247;
            this.C_OK = -11870592;
            this.C_SOFT_FILL = 369098751;
            this.C_SOFT_STROKE = 536870911;
            this.C_INSET = -15787728;
        } else {
            this.C_BG_TOP = -657155;
            this.C_BG_BOTTOM = -1577223;
            this.C_CARD = -1;
            this.C_STROKE = -2629136;
            this.C_TEXT = -15787219;
            this.C_SUB = -10193781;
            this.C_WARN = -4959479;
            this.C_ERR = -2349530;
            this.C_OK = -15293622;
            this.C_SOFT_FILL = 168762157;
            this.C_SOFT_STROKE = 437197613;
            this.C_INSET = -920069;
        }
        int i = z ? this.customDark : this.customLight;
        if (i != 0) {
            this.C_ACCENT = i;
        } else {
            int i2 = z ? this.accentDarkIndex : this.accentLightIndex;
            if (i2 < 0 || i2 >= ACCENT_DARK.length) {
                i2 = !z ? 1 : 0;
            }
            this.C_ACCENT = z ? ACCENT_DARK[i2] : ACCENT_LIGHT[i2];
        }
        this.C_ACCENT2 = blend(this.C_ACCENT, z ? -1 : -15787219, z ? 0.4f : 0.3f);
        boolean z2 = this.dark;
        this.C_CARD_ACTIVE = blend(z2 ? this.C_CARD : -1, this.C_ACCENT, z2 ? 0.18f : 0.1f);
        syncLauncherIcon(false);
        if (this.lastNotifAccent != 0 && this.lastNotifAccent != this.C_ACCENT) {
            syncCompanionLanguages();
        }
        this.lastNotifAccent = this.C_ACCENT;
        applySystemBarIcons();
    }

    private void applySystemBarIcons() {
        int i;
        View decorView = getWindow().getDecorView();
        int systemUiVisibility = decorView.getSystemUiVisibility();
        if (this.dark) {
            i = systemUiVisibility & (-8193);
            if (Build.VERSION.SDK_INT >= 26) {
                i = systemUiVisibility & (-8209);
            }
        } else {
            i = systemUiVisibility | 8192;
            if (Build.VERSION.SDK_INT >= 26) {
                i = systemUiVisibility | 8208;
            }
        }
        decorView.setSystemUiVisibility(i);
    }

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        CrashLog.install(getApplicationContext());
        boolean z = false;
        if (Build.VERSION.SDK_INT >= 30) {
            getWindow().setDecorFitsSystemWindows(false);
        }
        getWindow().setStatusBarColor(0);
        getWindow().setNavigationBarColor(0);
        getWindow().getDecorView().setLayoutDirection(0);
        String stringExtra = getIntent() == null ? null : getIntent().getStringExtra("lang");
        if (stringExtra != null && stringExtra.length() > 0) {
            TzStore.setAppLang(this, stringExtra);
        }
        L10n.setLang(TzStore.appLang(this));
        this.dark = TzStore.isDark(this);
        this.accentDarkIndex = TzStore.accentDark(this);
        this.accentLightIndex = TzStore.accentLight(this);
        this.customDark = TzStore.customDark(this);
        this.customLight = TzStore.customLight(this);
        applyPalette();
        this.clockFmt = new SimpleDateFormat("HH:mm:ss", Locale.US);
        this.dateFmt = new SimpleDateFormat(L10n.t("yyyy年M月d日 EEEE"), L10n.locale());
        this.dateFmtLang = L10n.lang();
        this.zones.clear();
        this.zones.addAll(TzStore.load(this));
        String systemZone = TzBackend.readSystemZone();
        this.lastZone = systemZone;
        this.activeCardZone = systemZone;
        this.uiScale = computeUiScale();
        setContentView(buildRoot());
        rebuildList(true);
        setTabImmediate(0);
        try {
            Shizuku.addRequestPermissionResultListener(this.permListener);
        } catch (Throwable unused) {
        }
        refreshClocks();
        refreshStatus();
        refreshCurrentCard(false);
        refreshHighlight(false);
        IntentFilter intentFilter = new IntentFilter("android.intent.action.TIMEZONE_CHANGED");
        int i = Build.VERSION.SDK_INT;
        BroadcastReceiver broadcastReceiver = this.tzReceiver;
        if (i >= 33) {
            registerReceiver(broadcastReceiver, intentFilter, 4);
        } else {
            registerReceiver(broadcastReceiver, intentFilter);
        }
        if (getIntent() != null && getIntent().getBooleanExtra("freeze", false)) {
            z = true;
        }
        this.freeze = z;
        this.ui.postDelayed(new Runnable() { // from class: com.tzswitch.zone.MainActivity.6
            @Override // java.lang.Runnable
            public void run() {
                MainActivity.this.refreshStatus();
            }
        }, 1400L);
        handleLaunchIntent(getIntent());
        if (TzStore.backendMode(this) == 0) {
            this.ui.postDelayed(new Runnable() { // from class: com.tzswitch.zone.MainActivity.7
                @Override // java.lang.Runnable
                public void run() {
                    MainActivity.this.showBackendOnboarding();
                }
            }, 560L);
            return;
        }
        if (!TzStore.onboarded(this)) {
            TzStore.setOnboarded(this, true);
            TzStore.setAnnouncedVersion(this, VERSION);
        }
        if (CrashLog.hasFresh(this)) {
            this.ui.postDelayed(new Runnable() { // from class: com.tzswitch.zone.MainActivity.8
                @Override // java.lang.Runnable
                public void run() {
                    MainActivity mainActivity = MainActivity.this;
                    mainActivity.showBanner(true, "最近一次崩溃已记录，可在设置 →运行 →崩溃日志查看", mainActivity.C_WARN);
                }
            }, 1200L);
        }
        announceIfNeeded();
    }

    @Override // android.app.Activity, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        boolean zIsDark = TzStore.isDark(this);
        this.titleNaturalH = 0;
        if (zIsDark != this.dark) {
            this.dark = zIsDark;
            rebuildAll(true);
            return;
        }
        FrameLayout frameLayout = this.headerArea;
        if (frameLayout != null) {
            frameLayout.post(new Runnable() { // from class: com.tzswitch.zone.MainActivity.9
                @Override // java.lang.Runnable
                public void run() {
                    MainActivity mainActivity = MainActivity.this;
                    mainActivity.layoutTitle(mainActivity.bannerCountdown > 0, false);
                }
            });
        }
        FrameLayout frameLayout2 = this.capsule;
        if (frameLayout2 == null || this.navIndicator == null) {
            return;
        }
        frameLayout2.post(new Runnable() { // from class: com.tzswitch.zone.MainActivity.10
            @Override // java.lang.Runnable
            public void run() {
                if (MainActivity.this.capsule == null || MainActivity.this.navIndicator == null) {
                    return;
                }
                int iBleed = MainActivity.this.dp(12);
                int iTabW = (MainActivity.this.capsule.getWidth() - MainActivity.this.dp(8)) / 2;
                int iTabH = MainActivity.this.capsule.getHeight() - MainActivity.this.dp(8);
                ViewGroup.LayoutParams layoutParams = MainActivity.this.navIndicator.getLayoutParams();
                layoutParams.width = iTabW + (iBleed * 2);
                if (iTabH > 0) {
                    layoutParams.height = iTabH + (iBleed * 2);
                }
                MainActivity.this.navIndicator.setLayoutParams(layoutParams);
                MainActivity mainActivity = MainActivity.this;
                mainActivity.setTabImmediate(mainActivity.tabIndex);
            }
        });
    }

    @Override // android.app.Activity
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleLaunchIntent(intent);
    }

    private void handleLaunchIntent(Intent intent) {
        if (intent == null) {
            return;
        }
        String stringExtra = intent.getStringExtra("zone");
        boolean booleanExtra = intent.getBooleanExtra("toggle", false);
        String stringExtra2 = intent.getStringExtra("tab");
        boolean booleanExtra2 = intent.getBooleanExtra("ipauto", false);
        boolean booleanExtra3 = intent.getBooleanExtra("ipautooff", false);
        boolean booleanExtra4 = intent.getBooleanExtra("ipcheck", false);
        Uri data = intent.getData();
        if (data != null) {
            if (stringExtra == null) {
                stringExtra = data.getQueryParameter("zone");
            }
            if (!booleanExtra) {
                booleanExtra = "true".equals(data.getQueryParameter("toggle"));
            }
            if (stringExtra2 == null) {
                stringExtra2 = data.getQueryParameter("tab");
            }
            if (!booleanExtra2) {
                booleanExtra2 = "true".equals(data.getQueryParameter("ipauto"));
            }
            if (!booleanExtra3) {
                booleanExtra3 = "true".equals(data.getQueryParameter("ipautooff"));
            }
            if (!booleanExtra4) {
                booleanExtra4 = "true".equals(data.getQueryParameter("ipcheck"));
            }
        }
        if (booleanExtra2 || booleanExtra3) {
            TzStore.setIpAuto(this, booleanExtra2);
            if (booleanExtra2) {
                stopZoneBar();
                startWatchService();
            } else {
                stopWatchService();
                TzStore.clearRestore(this);
                startZoneBar();
            }
            rebuildAll();
            showBanner(true, booleanExtra2 ? "已开启按 IP自动切换" : "已关闭按 IP自动切换", booleanExtra2 ? this.C_ACCENT : this.C_SUB);
            return;
        }
        if (stringExtra2 != null) {
            final int i = ("settings".equalsIgnoreCase(stringExtra2) || "1".equals(stringExtra2) || "2".equals(stringExtra2)) ? 1 : 0;
            this.ui.postDelayed(new Runnable() { // from class: com.tzswitch.zone.MainActivity.11
                @Override // java.lang.Runnable
                public void run() {
                    MainActivity.this.setTabImmediate(i);
                }
            }, 120L);
        }
        if (booleanExtra4) {
            this.ui.postDelayed(new Runnable() { // from class: com.tzswitch.zone.MainActivity.12
                @Override // java.lang.Runnable
                public void run() {
                    MainActivity.this.checkIpZone(false);
                }
            }, 350L);
            return;
        }
        if (stringExtra != null && stringExtra.length() > 0) {
            final String fZoneExtra = stringExtra;
            this.ui.postDelayed(new Runnable() { // from class: com.tzswitch.zone.MainActivity.13
                @Override // java.lang.Runnable
                public void run() {
                    MainActivity.this.switchTo(fZoneExtra, false, "快捷方式");
                }
            }, 380L);
        } else if (booleanExtra) {
            this.ui.postDelayed(new Runnable() { // from class: com.tzswitch.zone.MainActivity.14
                @Override // java.lang.Runnable
                public void run() {
                    MainActivity.this.toggleNext();
                }
            }, 380L);
        }
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        boolean zIsDark = TzStore.isDark(this);
        if (zIsDark != this.dark) {
            this.dark = zIsDark;
            rebuildAllNow();
        }
        if (this.diagPending) {
            this.diagPending = false;
            LinearLayout linearLayout = this.diagBox;
            if (linearLayout != null) {
                fillDiag(linearLayout, this.diagSummary);
            }
        }
        refreshClocks();
        refreshStatus();
        refreshCurrentCard(false);
        refreshHighlight(false);
        refreshAutoCard();
        refreshRestorePill();
        startWatchService();
        startZoneBar();
        TzTileService.requestRefresh(this);
        this.ui.removeCallbacks(this.ticker);
        if (this.freeze) {
            return;
        }
        this.ui.post(this.ticker);
    }

    @Override // android.app.Activity
    protected void onPause() {
        super.onPause();
        this.ui.removeCallbacks(this.ticker);
        this.dragScrollRunning = false;
    }

    @Override // android.app.Activity
    protected void onDestroy() {
        super.onDestroy();
        this.ui.removeCallbacks(this.ticker);
        this.ui.removeCallbacks(this.bannerTick);
        this.dragScrollRunning = false;
        ValueAnimator valueAnimator = this.headerAnim;
        if (valueAnimator != null) {
            valueAnimator.cancel();
        }
        ValueAnimator valueAnimator2 = this.tabColorAnim;
        if (valueAnimator2 != null) {
            valueAnimator2.cancel();
        }
        ObjectAnimator objectAnimator = this.bannerShake;
        if (objectAnimator != null) {
            objectAnimator.cancel();
        }
        ValueAnimator objectAnimator2 = this.navLiftAnim;
        if (objectAnimator2 != null) {
            objectAnimator2.cancel();
        }
        ValueAnimator valueAnimator3 = this.detectTimerAnim;
        if (valueAnimator3 != null) {
            valueAnimator3.cancel();
        }
        for (ValueAnimator valueAnimator4 : this.cardColorAnims.values()) {
            if (valueAnimator4 != null) {
                valueAnimator4.cancel();
            }
        }
        this.cardColorAnims.clear();
        try {
            unregisterReceiver(this.tzReceiver);
        } catch (Throwable unused) {
        }
        try {
            Shizuku.removeRequestPermissionResultListener(this.permListener);
        } catch (Throwable unused2) {
        }
        this.worker.shutdownNow();
    }

    private String shortTime(long j) {
        if (j <= 0) {
            return "--";
        }
        return new SimpleDateFormat(L10n.t("M月d日 HH:mm"), L10n.locale()).format(new Date(j));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onIpAutoChanged(boolean z) {
        TzStore.setIpAuto(this, z);
        if (z) {
            askNotificationPermission();
            TzStore.clearRestore(this);
            stopZoneBar();
            startWatchService();
            requestIgnoreBattery();
        } else {
            stopWatchService();
            startZoneBar();
        }
        TzTileService.requestRefresh(this);
        refreshAutoCard();
        refreshCurrentCard(false);
        refreshHighlight(false);
        refreshRestorePill();
        if (z) {
            checkIpZone(false);
        } else {
            showBanner(true, "已关闭按 IP自动切换", this.C_SUB);
        }
    }

    private void startWatchService() {
        if (TzStore.ipAuto(this)) {
            try {
                Intent intent = new Intent(this, (Class<?>) IpWatchService.class);
                if (Build.VERSION.SDK_INT >= 26) {
                    startForegroundService(intent);
                } else {
                    startService(intent);
                }
            } catch (Throwable th) {
                showBanner(true, "后台检测启动失败：" + th.getClass().getSimpleName(), this.C_WARN);
            }
        }
    }

    private void stopWatchService() {
        try {
            stopService(new Intent(this, (Class<?>) IpWatchService.class));
        } catch (Throwable unused) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void syncCompanionLanguages() {
        TzTileService.requestRefresh(this);
        if (IpWatchService.running && TzStore.ipAuto(this)) {
            try {
                startService(new Intent(this, (Class<?>) IpWatchService.class).setAction("refresh_lang"));
            } catch (Throwable unused) {
            }
        }
        if (ZoneBarService.running && TzStore.notifyBar(this) && !TzStore.ipAuto(this)) {
            try {
                startService(new Intent(this, (Class<?>) ZoneBarService.class).setAction("refresh"));
            } catch (Throwable unused2) {
            }
        }
    }

    private void requestIgnoreBattery() {
        try {
            PowerManager powerManager = (PowerManager) getSystemService("power");
            if (powerManager == null || powerManager.isIgnoringBatteryOptimizations(getPackageName())) {
                return;
            }
            Intent intent = new Intent("android.settings.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS");
            intent.setData(Uri.parse("package:" + getPackageName()));
            startActivity(intent);
        } catch (Throwable unused) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void askNotificationPermission() {
        if (Build.VERSION.SDK_INT < 33) {
            return;
        }
        try {
            if (checkSelfPermission("android.permission.POST_NOTIFICATIONS") == 0) {
                return;
            }
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, REQ_NOTIF);
        } catch (Throwable unused) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void checkIpZone(final boolean z) {
        if (this.ipChecking) {
            return;
        }
        this.ipChecking = true;
        if (!z) {
            showBanner(true, "正在检测 IP…", this.C_ACCENT);
            setIpCheckBusy(true);
        }
        new Thread(new Runnable() { // from class: com.tzswitch.zone.MainActivity.15
            @Override // java.lang.Runnable
            public void run() {
                final IpLocator.Result resultLookup = IpLocator.lookup(!z);
                MainActivity.this.ui.post(new Runnable() { // from class: com.tzswitch.zone.MainActivity.15.1
                    @Override // java.lang.Runnable
                    public void run() {
                        String str;
                        MainActivity.this.ipChecking = false;
                        MainActivity.this.setIpCheckBusy(false);
                        IpLocator.Result result = resultLookup;
                        if (result == null) {
                            if (z) {
                                return;
                            }
                            MainActivity.this.showBanner(true, "IP定位失败，请检查网络", MainActivity.this.C_WARN);
                            return;
                        }
                        String str2 = result.zone;
                        String strDefaultCity = TzStore.defaultCity(MainActivity.this, TzCatalog.offsetMinutes(str2));
                        if (strDefaultCity.length() > 0) {
                            str2 = strDefaultCity;
                        }
                        boolean zEquals = str2.equals(TzStore.ipZone(MainActivity.this));
                        TzStore.setIpZone(MainActivity.this, str2);
                        TzStore.setIpCheckedAt(MainActivity.this, System.currentTimeMillis());
                        MainActivity.this.showIpResultSuccess(str2);
                        boolean zEquals2 = str2.equals(TzBackend.readSystemZone());
                        boolean z2 = System.currentTimeMillis() - MainActivity.this.lastAutoSwitch > 8000;
                        int length = resultLookup.place.length();
                        IpLocator.Result result2 = resultLookup;
                        String str3 = length > 0 ? result2.place : result2.ip;
                        if (!zEquals2 && z2) {
                            MainActivity.this.lastAutoSwitch = System.currentTimeMillis();
                            MainActivity.this.applyZoneFromIp(str2, (z && zEquals) ? false : true, !z);
                        }
                        String str4 = "，正在切换";
                        if (!zEquals) {
                            MainActivity mainActivity = MainActivity.this;
                            StringBuilder sb = new StringBuilder("IP ");
                            sb.append(str3);
                            sb.append(" → ");
                            sb.append(TzCatalog.name(str2));
                            if (zEquals2) {
                                str4 = "（与时区一致）";
                            }
                            sb.append(str4);
                            mainActivity.showBanner(true, sb.toString(), MainActivity.this.C_ACCENT);
                        } else if (!z) {
                            MainActivity mainActivity2 = MainActivity.this;
                            if (zEquals2) {
                                str = "IP时区 " + TzCatalog.name(str2) + "，与系统一致";
                            } else {
                                str = "IP时区 " + TzCatalog.name(str2) + "，正在切换";
                            }
                            mainActivity2.showBanner(true, str, MainActivity.this.C_ACCENT);
                        }
                        MainActivity.this.refreshAutoCard();
                        MainActivity.this.refreshClocks();
                        MainActivity.this.refreshCurrentCard(true);
                        MainActivity.this.refreshHighlight(true);
                    }
                });
            }
        }, "ip-check").start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void applyZoneFromIp(String str, final boolean z, final boolean z2) {
        String strDefaultCity = TzStore.defaultCity(this, TzCatalog.offsetMinutes(str));
        final String fZone = strDefaultCity.length() > 0 ? strDefaultCity : str;
        this.worker.execute(new Runnable() { // from class: com.tzswitch.zone.MainActivity.16
            @Override // java.lang.Runnable
            public void run() {
                final TzBackend.Result timeZone = TzBackend.setTimeZone(MainActivity.this, fZone, "IP自动");
                final boolean zEquals = fZone.equals(TzBackend.readSystemZone());
                MainActivity.this.ui.post(new Runnable() { // from class: com.tzswitch.zone.MainActivity.16.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (zEquals && z2) {
                            MainActivity.this.showBanner(true, "已切换至 " + TzCatalog.name(fZone) + " · " + fZone, MainActivity.this.C_ACCENT);
                        }
                        if (!zEquals && z) {
                            MainActivity.this.lastAutoSwitch = System.currentTimeMillis() + 20000;
                            MainActivity.this.showBanner(true, "自动切换失败 · " + MainActivity.this.adviceFor(timeZone.code), MainActivity.this.C_WARN);
                        }
                        MainActivity.this.refreshClocks();
                        MainActivity.this.refreshCurrentCard(true);
                        MainActivity.this.refreshHighlight(true);
                        MainActivity.this.refreshStatus();
                    }
                });
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void refreshAutoCard() {
        if (this.autoCard == null || this.tvAutoZone == null) {
            return;
        }
        boolean z = TzStore.ipAuto(this) && TzStore.ipZone(this).length() > 0;
        this.autoCard.setVisibility(z ? 0 : 8);
        if (z) {
            String strIpZone = TzStore.ipZone(this);
            setTr(this.tvAutoZone, TzCatalog.name(strIpZone) + " · " + TzCatalog.utcLabel(strIpZone));
            setTr(this.tvAutoInfo, strIpZone + " · 更新于 " + shortTime(TzStore.ipCheckedAt(this)) + " · 不占用地区列表");
        }
    }

    private void announceIfNeeded() {
        if (VERSION.equals(TzStore.announcedVersion(this))) {
            return;
        }
        TzStore.setAnnouncedVersion(this, VERSION);
        this.ui.postDelayed(new Runnable() { // from class: com.tzswitch.zone.MainActivity.17
            @Override // java.lang.Runnable
            public void run() {
                MainActivity.this.showUpdateAnnouncement();
            }
        }, 660L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showUpdateAnnouncement() {
        if (isFinishing()) {
            return;
        }
        final Dialog dialog = new Dialog(this);
        dialog.getWindow().getDecorView().setLayoutDirection(0);
        dialog.requestWindowFeature(1);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        bg(linearLayout, this.C_CARD, this.C_STROKE, 1, 24);
        linearLayout.setPadding(dp(22), dp(20), dp(22), dp(16));
        TextView textViewLabel = label("本次更新", 9, this.C_ACCENT, false);
        textViewLabel.setLetterSpacing(0.16f);
        textViewLabel.setPadding(dp(9), dp(4), dp(9), dp(4));
        bg(textViewLabel, (this.C_ACCENT & 16777215) | 436207616, 0, 0, 10);
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.addView(textViewLabel);
        linearLayout.addView(linearLayout2);
        StringBuilder sb = new StringBuilder("已更新到 v");
        String[][] strArr = CHANGELOG;
        sb.append(strArr[0][0]);
        linearLayout.addView(label(sb.toString(), 18, this.C_TEXT, true), margin(0, dp(10), 0, dp(6)));
        TextView textViewLabelRaw = labelRaw(L10n.exact(strArr[0][1]), 12, this.C_SUB, false);
        textViewLabelRaw.setLineSpacing(dp(4), 1.0f);
        linearLayout.addView(textViewLabelRaw);
        TextView textViewLabel2 = label("查看完整更新日志", 11, this.C_ACCENT, false);
        textViewLabel2.setPadding(0, dp(14), 0, 0);
        textViewLabel2.setOnClickListener(new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.18
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
                MainActivity.this.showChangelogDialog();
            }
        });
        linearLayout.addView(textViewLabel2);
        TextView textViewLabel3 = label("知道了", 13, this.C_ACCENT, true);
        textViewLabel3.setGravity(17);
        textViewLabel3.setPadding(0, dp(11), 0, dp(11));
        int i = this.C_ACCENT;
        bg(textViewLabel3, (i & 16777215) | 436207616, i, 1, 14);
        attachPressBounce(textViewLabel3, 0.96f);
        textViewLabel3.setOnClickListener(new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.19
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
        linearLayout.addView(textViewLabel3, margin(0, dp(16), 0, 0));
        dialog.setContentView(linearLayout);
        dialog.setCanceledOnTouchOutside(true);
        applyDialogWindow(dialog, DIALOG_W);
        dialog.show();
    }

    private View buildRoot() {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setClipChildren(false);
        linearLayout.setClipToPadding(false);
        linearLayout.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{this.C_BG_TOP, this.C_BG_BOTTOM}));
        this.rootView = linearLayout;
        FrameLayout frameLayout = new FrameLayout(this);
        this.pageHost = frameLayout;
        frameLayout.setClipChildren(false);
        this.pageHost.setClipToPadding(false);
        linearLayout.addView(this.pageHost, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        ScrollView scrollViewBuildTimePage = buildTimePage();
        this.timeScroll = scrollViewBuildTimePage;
        this.pageHost.addView(scrollViewBuildTimePage, new FrameLayout.LayoutParams(-1, -1));
        ScrollView scrollViewBuildSettingsPage = buildSettingsPage();
        this.settingsScroll = scrollViewBuildSettingsPage;
        scrollViewBuildSettingsPage.setVisibility(8);
        this.pageHost.addView(this.settingsScroll, new FrameLayout.LayoutParams(-1, -1));
        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(-1, -2);
        layoutParams.gravity = 80;
        this.topFade = new SoftFadeView(this, true);
        FrameLayout.LayoutParams topFadeLp = new FrameLayout.LayoutParams(-1, dp(48));
        topFadeLp.gravity = 48;
        this.pageHost.addView(this.topFade, topFadeLp);
        this.bottomFade = new SoftFadeView(this, false);
        FrameLayout.LayoutParams bottomFadeLp = new FrameLayout.LayoutParams(-1, dp(140));
        bottomFadeLp.gravity = 80;
        this.pageHost.addView(this.bottomFade, bottomFadeLp);
        this.navBar = buildBottomNav();
        this.navBar.setLayerType(2, null);
        this.pageHost.addView(this.navBar, layoutParams);
        applyInsets();
        return linearLayout;
    }

    private ScrollView buildTimePage() {
        ScrollView scrollView = new ScrollView(this);
        this.scrollView = scrollView;
        scrollView.setOverScrollMode(2);
        scrollView.setVerticalScrollBarEnabled(false);
        scrollView.setFillViewport(true);
        this.scrollView.setClipToPadding(false);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setClipChildren(false);
        linearLayout.setClipToPadding(false);
        int iDp = dp(18);
        linearLayout.setPadding(iDp, dp(16), iDp, dp(88));
        this.scrollView.addView(linearLayout, new ViewGroup.LayoutParams(-1, -2));
        this.headerArea = new FrameLayout(this);
        this.titleNaturalH = 0;
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        linearLayout2.setPivotX(0.0f);
        linearLayout2.setPivotY(0.0f);
        this.titleGroup = linearLayout2;
        TextView textViewLabel = label("时区快切", 56, this.C_TEXT, true);
        textViewLabel.setLetterSpacing(0.02f);
        TextView textViewLabel2 = label("SYSTEM TIME ZONE SWITCHER · v1.4.2", 13, this.C_SUB, false);
        this.tvTitleSub = textViewLabel2;
        textViewLabel2.setLetterSpacing(0.13f);
        linearLayout2.addView(textViewLabel);
        linearLayout2.addView(this.tvTitleSub, margin(0, dp(3), 0, 0));
        this.headerArea.addView(linearLayout2, new FrameLayout.LayoutParams(-2, -2, 51));
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(0);
        linearLayout3.setGravity(16);
        linearLayout3.setPadding(dp(14), 0, dp(6), 0);
        int i = this.C_ACCENT;
        bg(linearLayout3, (i & 16777215) | 436207616, i, 1, 14);
        TextView textViewLabel3 = label("", 11, this.C_ACCENT, false);
        this.tvBanner = textViewLabel3;
        linearLayout3.addView(textViewLabel3, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView textViewLabel4 = label("", 10, this.C_SUB, true);
        this.tvBannerCount = textViewLabel4;
        textViewLabel4.setGravity(17);
        this.tvBannerCount.setTypeface(Typeface.MONOSPACE);
        this.tvBannerCount.setMinWidth(dp(18));
        linearLayout3.addView(this.tvBannerCount);
        TextView textViewLabel5 = label("×", 16, this.C_SUB, false);
        textViewLabel5.setGravity(17);
        textViewLabel5.setPadding(dp(10), dp(2), dp(10), dp(2));
        textViewLabel5.setOnClickListener(new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.20
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.hideBanner();
            }
        });
        linearLayout3.addView(textViewLabel5);
        this.bannerClose = textViewLabel5;
        linearLayout3.setAlpha(0.0f);
        linearLayout3.setVisibility(4);
        this.bannerBox = linearLayout3;
        this.bannerH = Math.max(dp(34), Math.round(dp(20) * fs()));
        this.headerArea.addView(linearLayout3, new FrameLayout.LayoutParams(-1, this.bannerH, 80));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.bottomMargin = dp(14);
        linearLayout.addView(this.headerArea, layoutParams);
        this.headerArea.post(new Runnable() { // from class: com.tzswitch.zone.MainActivity.21
            @Override // java.lang.Runnable
            public void run() {
                MainActivity.this.layoutTitle(false, false);
            }
        });
        LinearLayout linearLayout4 = new LinearLayout(this);
        linearLayout4.setOrientation(1);
        bg(linearLayout4, this.C_CARD, this.C_STROKE, 1, 20);
        linearLayout4.setPadding(dp(18), dp(16), dp(18), dp(14));
        linearLayout4.setElevation(0.0f);
        TextView textViewLabel6 = label("--", 22, this.C_TEXT, true);
        this.tvCurrentZone = textViewLabel6;
        textViewLabel6.setLetterSpacing(0.01f);
        this.tvCurrentCity = label("", 11, this.C_ACCENT, false);
        TextView textViewLabel7 = label("--:--:--", 38, this.C_TEXT, false);
        this.tvClockBig = textViewLabel7;
        textViewLabel7.setTypeface(Typeface.create("sans-serif-light", 0));
        this.tvClockBig.setLetterSpacing(0.03f);
        this.tvDate = label("", 11, this.C_SUB, false);
        linearLayout4.addView(caption("当前系统时区"));
        linearLayout4.addView(this.tvCurrentZone, margin(0, dp(3), 0, 0));
        linearLayout4.addView(this.tvCurrentCity, margin(0, dp(3), 0, 0));
        linearLayout4.addView(this.tvClockBig, margin(0, dp(9), 0, dp(2)));
        linearLayout4.addView(this.tvDate);
        HorizontalScrollView horizontalScrollView = new HorizontalScrollView(this);
        horizontalScrollView.setHorizontalScrollBarEnabled(false);
        horizontalScrollView.setOverScrollMode(2);
        LinearLayout linearLayout5 = new LinearLayout(this);
        linearLayout5.setOrientation(0);
        linearLayout5.setGravity(16);
        TextView textViewLabel8 = label("", 9, this.C_ACCENT, true);
        this.tvSameOffset = textViewLabel8;
        textViewLabel8.setPadding(dp(10), dp(5), dp(10), dp(5));
        View view = this.tvSameOffset;
        int i2 = this.C_ACCENT;
        bg(view, (i2 & 16777215) | 436207616, i2, 1, 13);
        this.tvSameOffset.setVisibility(8);
        attachPressBounce(this.tvSameOffset, 0.94f);
        this.tvSameOffset.setOnClickListener(new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.22
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                Object tag = view2.getTag();
                if (tag instanceof String) {
                    String str = (String) tag;
                    if (str.length() > 0) {
                        MainActivity.this.switchTo(str, true, "默认城市");
                    }
                }
            }
        });
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-2, -2);
        layoutParams2.rightMargin = dp(7);
        linearLayout5.addView(this.tvSameOffset, layoutParams2);
        TextView textViewLabel9 = label("", 9, this.C_TEXT, true);
        this.tvPrevZone = textViewLabel9;
        textViewLabel9.setPadding(dp(10), dp(5), dp(10), dp(5));
        bg(this.tvPrevZone, this.C_SOFT_FILL, this.C_SOFT_STROKE, 1, 13);
        this.tvPrevZone.setVisibility(8);
        attachPressBounce(this.tvPrevZone, 0.94f);
        this.tvPrevZone.setOnClickListener(new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.23
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                Object tag = view2.getTag();
                if (tag instanceof String) {
                    String str = (String) tag;
                    if (str.length() > 0) {
                        MainActivity.this.switchTo(str, false, "一键回退");
                    }
                }
            }
        });
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(-2, -2);
        layoutParams3.rightMargin = dp(7);
        linearLayout5.addView(this.tvPrevZone, layoutParams3);
        TextView textViewLabel10 = label("⏱ 定时恢复", 9, this.C_SUB, true);
        this.tvRestorePill = textViewLabel10;
        textViewLabel10.setPadding(dp(10), dp(5), dp(10), dp(5));
        bg(this.tvRestorePill, this.C_SOFT_FILL, this.C_SOFT_STROKE, 1, 13);
        attachPressBounce(this.tvRestorePill, 0.94f);
        this.tvRestorePill.setOnClickListener(new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.24
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                MainActivity.this.showRestoreTimerDialog();
            }
        });
        linearLayout5.addView(this.tvRestorePill);
        horizontalScrollView.addView(linearLayout5);
        linearLayout4.addView(horizontalScrollView, margin(0, dp(10), 0, 0));
        linearLayout.addView(linearLayout4, margin(0, 0, 0, dp(14)));
        LinearLayout linearLayout6 = new LinearLayout(this);
        this.autoCard = linearLayout6;
        linearLayout6.setOrientation(1);
        bg(this.autoCard, this.C_CARD, this.C_STROKE, 1, 20);
        this.autoCard.setPadding(dp(18), dp(14), dp(18), dp(14));
        attachPressBounce(this.autoCard, 0.975f);
        TextView textViewLabel11 = label("自动时区 · 按 IP定位", 9, this.C_ACCENT, false);
        textViewLabel11.setLetterSpacing(0.06f);
        this.tvAutoZone = label("--", 17, this.C_TEXT, true);
        this.tvAutoInfo = label("", 10, this.C_SUB, false);
        this.autoCard.addView(textViewLabel11);
        this.autoCard.addView(this.tvAutoZone, margin(0, dp(4), 0, 0));
        this.autoCard.addView(this.tvAutoInfo, margin(0, dp(3), 0, 0));
        this.autoCard.setOnClickListener(new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.25
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                MainActivity.this.haptic(view2, 3);
                MainActivity.this.checkIpZone(false);
            }
        });
        linearLayout.addView(this.autoCard, margin(0, 0, 0, dp(14)));
        refreshAutoCard();
        LinearLayout linearLayout7 = new LinearLayout(this);
        linearLayout7.setOrientation(0);
        linearLayout7.setGravity(16);
        TextView textViewLabel12 = label("地区列表", 9, this.C_SUB, false);
        this.tvListTitle = textViewLabel12;
        textViewLabel12.setLetterSpacing(0.06f);
        this.tvListTitle.setSingleLine(true);
        this.tvListTitle.setEllipsize(TextUtils.TruncateAt.END);
        linearLayout7.addView(this.tvListTitle, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView textViewLabel13 = label("⇄ 换算", 10, this.C_TEXT, true);
        textViewLabel13.setPadding(dp(10), dp(7), dp(10), dp(7));
        bg(textViewLabel13, this.C_SOFT_FILL, this.C_SOFT_STROKE, 1, 18);
        attachPressBounce(textViewLabel13, 0.94f);
        textViewLabel13.setOnClickListener(new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.26
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                MainActivity.this.haptic(view2, 3);
                MainActivity.this.showConverterDialog();
            }
        });
        LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(-2, -2);
        layoutParams4.rightMargin = dp(7);
        linearLayout7.addView(textViewLabel13, layoutParams4);
        TextView textViewLabel14 = label("＋ 添加", 11, this.C_ACCENT, true);
        this.tvAdd = textViewLabel14;
        textViewLabel14.setPadding(dp(12), dp(7), dp(12), dp(7));
        View view2 = this.tvAdd;
        int i3 = this.C_ACCENT;
        bg(view2, (i3 & 16777215) | 436207616, i3, 1, 18);
        attachPressBounce(this.tvAdd, 0.94f);
        this.tvAdd.setOnClickListener(new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.27
            @Override // android.view.View.OnClickListener
            public void onClick(View view3) {
                MainActivity.this.haptic(view3, 3);
                MainActivity.this.showAddDialog();
            }
        });
        linearLayout7.addView(this.tvAdd);
        linearLayout.addView(linearLayout7, margin(dp(2), dp(2), 0, dp(10)));
        DragListBox dragListBox = new DragListBox(this);
        this.listBox = dragListBox;
        dragListBox.setOrientation(1);
        linearLayout.addView(this.listBox, new LinearLayout.LayoutParams(-1, -2));
        LinearLayout linearLayout8 = new LinearLayout(this);
        linearLayout8.setOrientation(0);
        linearLayout8.setGravity(16);
        bg(linearLayout8, this.C_CARD, this.C_STROKE, 1, 16);
        linearLayout8.setPadding(dp(14), dp(12), dp(12), dp(12));
        this.statusDot = new View(this);
        LinearLayout.LayoutParams layoutParams5 = new LinearLayout.LayoutParams(dp(9), dp(9));
        layoutParams5.rightMargin = dp(9);
        this.statusDot.setBackground(dotDrawable(this.C_SUB));
        linearLayout8.addView(this.statusDot, layoutParams5);
        TextView textViewLabel15 = label("检测中…", 12, this.C_TEXT, false);
        this.tvStatus = textViewLabel15;
        linearLayout8.addView(textViewLabel15, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView textViewLabel16 = label("刷新", 11, this.C_ACCENT, true);
        this.tvAction = textViewLabel16;
        textViewLabel16.setPadding(dp(13), dp(7), dp(13), dp(7));
        bg(this.tvAction, 0, this.C_ACCENT, 1, 20);
        attachPressBounce(this.tvAction, 0.93f);
        this.tvAction.setOnClickListener(new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.28
            @Override // android.view.View.OnClickListener
            public void onClick(View view3) {
                MainActivity.this.haptic(view3, 3);
                MainActivity.this.onActionClick();
            }
        });
        linearLayout8.addView(this.tvAction);
        linearLayout.addView(linearLayout8, margin(0, dp(10), 0, dp(12)));
        TextView textViewLabel17 = label("", 9, this.C_SUB, false);
        this.tvHint = textViewLabel17;
        textViewLabel17.setLineSpacing(dp(3), 1.0f);
        linearLayout.addView(this.tvHint, margin(dp(2), dp(2), dp(2), 0));
        return this.scrollView;
    }

    private View buildCard(final String str) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        bg(linearLayout, this.C_CARD, this.C_STROKE, 1, 16);
        linearLayout.setPadding(dp(4), fdp(11), dp(8), fdp(11));
        linearLayout.setElevation(0.0f);
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(-1, -2));
        DragHandleView dragHandleView = new DragHandleView(this);
        dragHandleView.setOnTouchListener(dragTouch(linearLayout));
        linearLayout2.addView(dragHandleView, new LinearLayout.LayoutParams(dp(30), -1));
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(1);
        LinearLayout linearLayout4 = new LinearLayout(this);
        linearLayout4.setOrientation(0);
        linearLayout4.setGravity(16);
        TextView textViewLabel = label(TzCatalog.name(str), 17, this.C_TEXT, true);
        TextView textViewLabel2 = label("", 9, this.C_ACCENT, true);
        linearLayout4.addView(textViewLabel);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
        layoutParams.leftMargin = dp(8);
        linearLayout4.addView(textViewLabel2, layoutParams);
        TextView textViewLabelRaw = labelRaw(str, 9, this.C_SUB, false);
        textViewLabelRaw.setLetterSpacing(0.04f);
        LinearLayout linearLayout5 = new LinearLayout(this);
        linearLayout5.setOrientation(0);
        linearLayout5.setGravity(16);
        TextView textViewLabelRaw2 = labelRaw("--:--:--", 13, this.C_TEXT, false);
        textViewLabelRaw2.setTypeface(Typeface.MONOSPACE);
        TextView textViewLabelRaw3 = labelRaw(TzCatalog.utcLabel(str), 9, this.C_ACCENT2, false);
        linearLayout5.addView(textViewLabelRaw2);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-2, -2);
        layoutParams2.leftMargin = dp(10);
        linearLayout5.addView(textViewLabelRaw3, layoutParams2);
        TextView textViewLabel3 = label("", 9, this.C_SUB, true);
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(-2, -2);
        layoutParams3.leftMargin = dp(8);
        linearLayout5.addView(textViewLabel3, layoutParams3);
        TextView textViewLabel4 = label("", 9, this.C_WARN, true);
        textViewLabel4.setVisibility(8);
        LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(-2, -2);
        layoutParams4.leftMargin = dp(7);
        linearLayout5.addView(textViewLabel4, layoutParams4);
        TextView textViewLabelRaw4 = labelRaw("", 9, this.C_ACCENT2, true);
        textViewLabelRaw4.setVisibility(8);
        LinearLayout.LayoutParams layoutParams5 = new LinearLayout.LayoutParams(-2, -2);
        layoutParams5.leftMargin = dp(7);
        linearLayout5.addView(textViewLabelRaw4, layoutParams5);
        linearLayout3.addView(linearLayout4);
        linearLayout3.addView(textViewLabelRaw, margin(0, dp(2), 0, 0));
        linearLayout3.addView(linearLayout5, margin(0, dp(5), 0, 0));
        linearLayout2.addView(linearLayout3, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView textViewLabelRaw5 = labelRaw("×", 16, this.C_SUB, false);
        textViewLabelRaw5.setGravity(17);
        bg(textViewLabelRaw5, this.C_SOFT_FILL, this.C_SOFT_STROKE, 1, 15);
        attachPressBounce(textViewLabelRaw5, 0.88f);
        textViewLabelRaw5.setOnClickListener(new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.29
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.confirmRemove(str);
            }
        });
        linearLayout2.addView(textViewLabelRaw5, new LinearLayout.LayoutParams(fdp(28), fdp(28)));
        linearLayout.setTag(linearLayout2);
        linearLayout.setHapticFeedbackEnabled(false);
        attachPressBounce(linearLayout, 0.972f);
        linearLayout.setOnClickListener(new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.30
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.switchTo(str, false, "手动");
            }
        });
        this.timeViews.add(textViewLabelRaw2);
        this.badgeViews.add(textViewLabel2);
        this.relViews.add(textViewLabel3);
        this.dayViews.add(textViewLabel4);
        this.dstViews.add(textViewLabelRaw4);
        return linearLayout;
    }

    private void applyInsets() {
        View view = this.rootView;
        if (view == null) {
            return;
        }
        view.setPadding(0, 0, 0, 0);
        if (Build.VERSION.SDK_INT < 30) {
            applyEdgeInsets(dp(24), dp(16));
            return;
        }
        WindowInsets existing = getWindow().getDecorView().getRootWindowInsets();
        if (existing != null) {
            applyEdgeInsets(existing);
        }
        view.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override // android.view.View.OnApplyWindowInsetsListener
            public WindowInsets onApplyWindowInsets(View view2, WindowInsets windowInsets) {
                view2.setPadding(0, 0, 0, 0);
                MainActivity.this.applyEdgeInsets(windowInsets);
                return windowInsets;
            }
        });
    }

    private void applyEdgeInsets(WindowInsets windowInsets) {
        if (windowInsets == null) {
            return;
        }
        Insets insets = windowInsets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
        applyEdgeInsets(insets.top, insets.bottom);
    }

    private void applyEdgeInsets(int iTop, int iBottom) {
        View child;
        if (this.timeScroll != null && (child = this.timeScroll.getChildAt(0)) != null) {
            child.setPadding(dp(18), iTop + dp(16), dp(18), iBottom + dp(88));
        }
        if (this.settingsScroll != null && (child = this.settingsScroll.getChildAt(0)) != null) {
            child.setPadding(dp(18), iTop + dp(16), dp(18), iBottom + dp(88));
        }
        if (this.topFade != null) {
            ViewGroup.LayoutParams lp = this.topFade.getLayoutParams();
            if (lp != null && lp.height != iTop + dp(18)) {
                lp.height = iTop + dp(18);
                this.topFade.setLayoutParams(lp);
            }
            ((SoftFadeView) this.topFade).refresh();
        }
        if (this.bottomFade != null) {
            ViewGroup.LayoutParams lp2 = this.bottomFade.getLayoutParams();
            if (lp2 != null && lp2.height != iBottom + dp(112)) {
                lp2.height = iBottom + dp(112);
                this.bottomFade.setLayoutParams(lp2);
            }
            ((SoftFadeView) this.bottomFade).refresh();
        }
        if (this.navBar != null && (this.navBar.getLayoutParams() instanceof FrameLayout.LayoutParams)) {
            FrameLayout.LayoutParams lp3 = (FrameLayout.LayoutParams) this.navBar.getLayoutParams();
            if (lp3.bottomMargin != iBottom) {
                lp3.bottomMargin = iBottom;
                this.navBar.setLayoutParams(lp3);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void layoutTitle(final boolean z, boolean z2) {
        FrameLayout frameLayout;
        int iMax;
        if (this.titleGroup == null || (frameLayout = this.headerArea) == null) {
            return;
        }
        int width = frameLayout.getWidth();
        if (width <= 0) {
            this.headerArea.post(new Runnable() { // from class: com.tzswitch.zone.MainActivity.32
                @Override // java.lang.Runnable
                public void run() {
                    MainActivity.this.layoutTitle(z, false);
                }
            });
            return;
        }
        if (this.titleNaturalH <= 0) {
            int measuredHeight = this.titleGroup.getMeasuredHeight();
            this.titleNaturalH = measuredHeight;
            if (measuredHeight <= 0) {
                this.headerArea.post(new Runnable() { // from class: com.tzswitch.zone.MainActivity.33
                    @Override // java.lang.Runnable
                    public void run() {
                        MainActivity.this.layoutTitle(z, false);
                    }
                });
                return;
            }
        }
        int i = this.titleNaturalH;
        int measuredWidth = this.titleGroup.getMeasuredWidth();
        float fMin = measuredWidth > 0 ? Math.min(1.08f, (width * 0.72f) / measuredWidth) : 1.0f;
        if (z) {
            fMin = 0.62f;
        }
        final float f = fMin;
        if (this.titleGroup.getLayoutParams() instanceof FrameLayout.LayoutParams) {
            FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) this.titleGroup.getLayoutParams();
            if (layoutParams.height != i) {
                layoutParams.height = i;
                layoutParams.gravity = 51;
                this.titleGroup.setLayoutParams(layoutParams);
            }
        }
        this.titleGroup.setPivotX(0.0f);
        this.titleGroup.setPivotY(0.0f);
        if (z) {
            int iDp = this.bannerH;
            if (iDp <= 0) {
                iDp = dp(34);
            }
            iMax = Math.max(Math.round(i * f) + iDp + dp(8), dp(88));
        } else {
            iMax = Math.max(Math.round(i * f) + dp(6), dp(42));
        }
        final int i2 = iMax;
        final ViewGroup.LayoutParams layoutParams2 = this.headerArea.getLayoutParams();
        ValueAnimator valueAnimator = this.headerAnim;
        if (valueAnimator != null) {
            this.headerAnim = null;
            valueAnimator.cancel();
        }
        if (!z2 || layoutParams2 == null) {
            this.titleGroup.setScaleX(f);
            this.titleGroup.setScaleY(f);
            if (layoutParams2 == null || layoutParams2.height == i2) {
                return;
            }
            layoutParams2.height = i2;
            this.headerArea.setLayoutParams(layoutParams2);
            return;
        }
        final float scaleX = this.titleGroup.getScaleX();
        final int height = layoutParams2.height > 0 ? layoutParams2.height : this.headerArea.getHeight();
        if (height != i2 || Math.abs(scaleX - f) >= 0.001f) {
            ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(0.0f, 1.0f);
            this.headerAnim = valueAnimatorOfFloat;
            valueAnimatorOfFloat.setDuration(240L);
            this.headerAnim.setInterpolator(EASE);
            this.headerAnim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.tzswitch.zone.MainActivity.34
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator valueAnimator2) {
                    float fFloatValue = ((Float) valueAnimator2.getAnimatedValue()).floatValue();
                    float f2 = scaleX;
                    float f3 = f2 + ((f - f2) * fFloatValue);
                    MainActivity.this.titleGroup.setScaleX(f3);
                    MainActivity.this.titleGroup.setScaleY(f3);
                    int iRound = Math.round(height + ((i2 - height) * fFloatValue));
                    if (layoutParams2.height != iRound) {
                        layoutParams2.height = iRound;
                        MainActivity.this.headerArea.requestLayout();
                    }
                }
            });
            this.headerAnim.addListener(new AnimatorListenerAdapter() { // from class: com.tzswitch.zone.MainActivity.35
                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationEnd(Animator animator) {
                    if (MainActivity.this.headerAnim != animator) {
                        return;
                    }
                    MainActivity.this.headerAnim = null;
                    MainActivity.this.titleGroup.setScaleX(f);
                    MainActivity.this.titleGroup.setScaleY(f);
                    int i3 = layoutParams2.height;
                    int i4 = i2;
                    if (i3 != i4) {
                        layoutParams2.height = i4;
                        MainActivity.this.headerArea.requestLayout();
                    }
                }
            });
            this.headerAnim.start();
        }
    }

    private View buildBottomNav() {
        final int iBleed = dp(12);
        final int iPad = dp(4);
        int iScreenW = getResources().getDisplayMetrics().widthPixels;
        int iCapsuleW = Math.min(dp(310), Math.max(dp(220), iScreenW - dp(36)));
        int iCapsuleH = dp(54);
        int iTabW = (iCapsuleW - (iPad * 2)) / 2;
        int iTabH = iCapsuleH - (iPad * 2);

        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(1);
        linearLayout.setClipChildren(false);
        linearLayout.setClipToPadding(false);
        linearLayout.setPadding(dp(6), dp(0), dp(6), dp(0));

        FrameLayout navShell = new FrameLayout(this);
        navShell.setClipChildren(false);
        navShell.setClipToPadding(false);

        View capsuleBg = new View(this);
        capsuleBg.setBackground(panel(this.C_CARD, this.C_STROKE, 1, 27));
        FrameLayout.LayoutParams bgLp = new FrameLayout.LayoutParams(iCapsuleW, iCapsuleH);
        bgLp.setMargins(iBleed, iBleed, iBleed, iBleed);
        navShell.addView(capsuleBg, bgLp);

        LiquidNavIndicator liquidNavIndicator = new LiquidNavIndicator(this, iBleed, dp(8));
        this.navIndicator = liquidNavIndicator;
        liquidNavIndicator.setTranslationX(iTabW * this.tabIndex);
        FrameLayout.LayoutParams indLp = new FrameLayout.LayoutParams(iTabW + (iBleed * 2), iTabH + (iBleed * 2));
        indLp.leftMargin = iPad;
        indLp.topMargin = iPad;
        navShell.addView(liquidNavIndicator, indLp);

        FrameLayout frameLayout = new FrameLayout(this);
        frameLayout.setClipToOutline(false);
        frameLayout.setClipChildren(false);
        frameLayout.setClipToPadding(false);
        frameLayout.setPadding(iPad, iPad, iPad, iPad);
        this.capsule = frameLayout;

        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        this.tvTabs = new TextView[2];
        String[] strArr = {"时区", "设置"};
        for (int i = 0; i < 2; i++) {
            TextView textViewLabel = label(strArr[i], 11, this.C_SUB, true);
            textViewLabel.setGravity(17);
            textViewLabel.setPadding(0, fdp(9), 0, fdp(9));
            linearLayout2.addView(textViewLabel, new LinearLayout.LayoutParams(0, -1, 1.0f));
            this.tvTabs[i] = textViewLabel;
        }
        frameLayout.addView(linearLayout2, new FrameLayout.LayoutParams(-1, -1));
        frameLayout.setClickable(true);
        frameLayout.setOnTouchListener(new View.OnTouchListener() { // from class: com.tzswitch.zone.MainActivity.36
            float downTx;
            float downX;
            boolean dragging;

            private boolean isOnIndicator(MotionEvent motionEvent) {
                if (MainActivity.this.navIndicator == null || MainActivity.this.capsule == null) {
                    return false;
                }
                float fTabW = (MainActivity.this.capsule.getWidth() - MainActivity.this.dp(8)) / 2.0f;
                float fTx = MainActivity.this.navIndicator.getTranslationX();
                float fPad = MainActivity.this.dp(4);
                float x = motionEvent.getX();
                float y = motionEvent.getY();
                return x >= fPad + fTx && x <= fPad + fTx + fTabW && y >= fPad && y <= ((float) MainActivity.this.capsule.getHeight()) - fPad;
            }

            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View view, MotionEvent motionEvent) {
                if (MainActivity.this.navIndicator == null || view.getWidth() == 0) {
                    return false;
                }
                float width = (view.getWidth() - MainActivity.this.dp(8)) / 2.0f;
                int actionMasked = motionEvent.getActionMasked();
                if (actionMasked != 0) {
                    if (actionMasked != 1) {
                        if (actionMasked == 2) {
                            float x = motionEvent.getX() - this.downX;
                            if (!this.dragging && Math.abs(x) > MainActivity.this.dp(3)) {
                                this.dragging = true;
                                if (!MainActivity.this.navLifted) {
                                    MainActivity.this.pressNavIndicator();
                                }
                            }
                            if (this.dragging) {
                                float fMax = Math.max(0.0f, Math.min(width, this.downTx + x));
                                MainActivity.this.navIndicator.setTranslationX(fMax);
                                if (width > 0.0f) {
                                    MainActivity.this.updateTabColorsForProgress(fMax / width);
                                }
                            }
                            return true;
                        }
                        if (actionMasked != 3) {
                            return false;
                        }
                    }
                    MainActivity.this.releaseNavIndicator();
                    boolean toRight = this.dragging ? MainActivity.this.navIndicator.getTranslationX() > (width / 2.0f) : motionEvent.getX() > ((float) view.getWidth()) / 2.0f;
                    int i2 = toRight ? 1 : 0;
                    this.dragging = false;
                    boolean z = i2 == MainActivity.this.tabIndex;
                    MainActivity.this.setTab(i2);
                    if (z) {
                        MainActivity.this.navIndicator.animate().translationX(width * MainActivity.this.tabIndex).setDuration(MainActivity.DUR_BASE).setInterpolator(MainActivity.EASE).start();
                        MainActivity.this.updateTabColors(true);
                    }
                    return true;
                }
                this.downX = motionEvent.getX();
                this.downTx = MainActivity.this.navIndicator.getTranslationX();
                this.dragging = false;
                MainActivity.this.navIndicator.animate().cancel();
                if (isOnIndicator(motionEvent)) {
                    MainActivity.this.pressNavIndicator();
                }
                MainActivity.this.haptic(view, 3);
                return true;
            }
        });

        FrameLayout.LayoutParams capLp = new FrameLayout.LayoutParams(iCapsuleW, iCapsuleH);
        capLp.setMargins(iBleed, iBleed, iBleed, iBleed);
        navShell.addView(frameLayout, capLp);

        linearLayout.addView(navShell, new LinearLayout.LayoutParams(iCapsuleW + (iBleed * 2), iCapsuleH + (iBleed * 2)));
        frameLayout.post(new Runnable() { // from class: com.tzswitch.zone.MainActivity.37
            @Override // java.lang.Runnable
            public void run() {
                if (MainActivity.this.capsule == null || MainActivity.this.navIndicator == null) {
                    return;
                }
                int iCurTabW = (MainActivity.this.capsule.getWidth() - MainActivity.this.dp(8)) / 2;
                int iCurTabH = MainActivity.this.capsule.getHeight() - MainActivity.this.dp(8);
                ViewGroup.LayoutParams layoutParams = MainActivity.this.navIndicator.getLayoutParams();
                layoutParams.width = iCurTabW + (iBleed * 2);
                if (iCurTabH > 0) {
                    layoutParams.height = iCurTabH + (iBleed * 2);
                }
                MainActivity.this.navIndicator.setLayoutParams(layoutParams);
                MainActivity mainActivity = MainActivity.this;
                mainActivity.setTabImmediate(mainActivity.tabIndex);
            }
        });
        return linearLayout;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void pressNavIndicator() {
        if (this.navIndicator == null) {
            return;
        }
        this.navLifted = true;
        ValueAnimator valueAnimator = this.navLiftAnim;
        if (valueAnimator != null) {
            valueAnimator.cancel();
            this.navLiftAnim = null;
        }
        ValueAnimator anim = ValueAnimator.ofFloat(this.navIndicator.getLift(), 1.0f);
        anim.setDuration(175L);
        anim.setInterpolator(new OvershootInterpolator(1.15f));
        anim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator animation) {
                if (MainActivity.this.navIndicator != null) {
                    MainActivity.this.navIndicator.setLift(((Float) animation.getAnimatedValue()).floatValue());
                }
            }
        });
        this.navLiftAnim = anim;
        anim.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void releaseNavIndicator() {
        if (!this.navLifted || this.navIndicator == null) {
            return;
        }
        this.navLifted = false;
        ValueAnimator valueAnimator = this.navLiftAnim;
        if (valueAnimator != null) {
            valueAnimator.cancel();
            this.navLiftAnim = null;
        }
        ValueAnimator anim = ValueAnimator.ofFloat(this.navIndicator.getLift(), 0.0f);
        anim.setDuration(220L);
        anim.setInterpolator(new OvershootInterpolator(1.45f));
        anim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator animation) {
                if (MainActivity.this.navIndicator != null) {
                    MainActivity.this.navIndicator.setLift(((Float) animation.getAnimatedValue()).floatValue());
                }
            }
        });
        this.navLiftAnim = anim;
        anim.start();
    }

    private View pageAt(int i) {
        return i == 0 ? this.timeScroll : this.settingsScroll;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setTabImmediate(int i) {
        this.tabIndex = i;
        this.pageSeq++;
        LiquidNavIndicator liquidNavIndicator = this.navIndicator;
        if (liquidNavIndicator != null) {
            liquidNavIndicator.animate().cancel();
            FrameLayout frameLayout = this.capsule;
            if (frameLayout != null && frameLayout.getWidth() > 0) {
                this.navIndicator.setTranslationX(((this.capsule.getWidth() - dp(8)) / 2.0f) * i);
            }
        }
        int i2 = 0;
        while (i2 < 2) {
            View viewPageAt = pageAt(i2);
            if (viewPageAt != null) {
                viewPageAt.animate().cancel();
                viewPageAt.setVisibility(i2 == i ? 0 : 8);
                viewPageAt.setAlpha(1.0f);
                viewPageAt.setTranslationX(0.0f);
                viewPageAt.setScaleX(1.0f);
                viewPageAt.setScaleY(1.0f);
            }
            i2++;
        }
        updateTabColors(false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setTab(int i) {
        FrameLayout frameLayout;
        int i2 = this.tabIndex;
        if (i == i2) {
            return;
        }
        this.tabIndex = i;
        final int i3 = this.pageSeq + 1;
        this.pageSeq = i3;
        if (this.navIndicator != null && (frameLayout = this.capsule) != null && frameLayout.getWidth() > 0) {
            this.navIndicator.animate().translationX(((this.capsule.getWidth() - dp(8)) / 2.0f) * i).setDuration(DUR_SLOW).setInterpolator(EASE).start();
        }
        updateTabColors(true);
        final View viewPageAt = pageAt(i);
        final View viewPageAt2 = pageAt(i2);
        if (viewPageAt == null || viewPageAt2 == null) {
            return;
        }
        viewPageAt2.animate().cancel();
        viewPageAt.animate().cancel();
        viewPageAt.setVisibility(0);
        viewPageAt.setAlpha(0.0f);
        viewPageAt.setTranslationX(dp(i > i2 ? 22 : -22));
        viewPageAt.setScaleX(0.985f);
        viewPageAt.setScaleY(0.985f);
        ViewPropertyAnimator duration = viewPageAt.animate().alpha(1.0f).translationX(0.0f).scaleX(1.0f).scaleY(1.0f).setDuration(230L);
        Interpolator interpolator = EASE;
        duration.setInterpolator(interpolator).start();
        viewPageAt2.animate().alpha(0.0f).translationX(dp(i > i2 ? -12 : 12)).scaleX(0.988f).scaleY(0.988f).setDuration(160L).setInterpolator(interpolator).withEndAction(new Runnable() { // from class: com.tzswitch.zone.MainActivity.38
            @Override // java.lang.Runnable
            public void run() {
                MainActivity.this.finishPageSwitch(viewPageAt, viewPageAt2, i3);
            }
        }).start();
        this.ui.postDelayed(new Runnable() { // from class: com.tzswitch.zone.MainActivity.39
            @Override // java.lang.Runnable
            public void run() {
                MainActivity.this.finishPageSwitch(viewPageAt, viewPageAt2, i3);
            }
        }, 320L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void finishPageSwitch(View view, View view2, int i) {
        if (i != this.pageSeq) {
            return;
        }
        if (view2 != null && view2 != pageAt(this.tabIndex)) {
            view2.setVisibility(8);
            view2.setAlpha(1.0f);
            view2.setTranslationX(0.0f);
            view2.setScaleX(1.0f);
            view2.setScaleY(1.0f);
        }
        if (view != null) {
            view.setVisibility(0);
            view.setAlpha(1.0f);
            view.setTranslationX(0.0f);
            view.setScaleX(1.0f);
            view.setScaleY(1.0f);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateTabColorsForProgress(float f) {
        TextView[] textViewArr = this.tvTabs;
        if (textViewArr == null || textViewArr.length < 2) {
            return;
        }
        ValueAnimator valueAnimator = this.tabColorAnim;
        if (valueAnimator != null) {
            valueAnimator.cancel();
            this.tabColorAnim = null;
        }
        float fMax = Math.max(0.0f, Math.min(1.0f, f));
        TextView textView = this.tvTabs[0];
        if (textView != null) {
            textView.setTextColor(blend(this.C_ACCENT, this.C_SUB, fMax));
            float f2 = 1.0f - (fMax * 0.06f);
            this.tvTabs[0].setScaleX(f2);
            this.tvTabs[0].setScaleY(f2);
        }
        TextView textView2 = this.tvTabs[1];
        if (textView2 != null) {
            textView2.setTextColor(blend(this.C_SUB, this.C_ACCENT, fMax));
            float f3 = (fMax * 0.06f) + 0.94f;
            this.tvTabs[1].setScaleX(f3);
            this.tvTabs[1].setScaleY(f3);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateTabColors(boolean z) {
        TextView[] textViewArr = this.tvTabs;
        if (textViewArr == null || textViewArr.length == 0) {
            return;
        }
        ValueAnimator valueAnimator = this.tabColorAnim;
        if (valueAnimator != null) {
            valueAnimator.cancel();
            this.tabColorAnim = null;
        }
        final int length = this.tvTabs.length;
        final int[] iArr = new int[length];
        final int[] iArr2 = new int[length];
        final float[] fArr = new float[length];
        final float[] fArr2 = new float[length];
        int i = 0;
        while (i < length) {
            TextView textView = this.tvTabs[i];
            if (textView != null) {
                iArr[i] = textView.getCurrentTextColor();
                iArr2[i] = i == this.tabIndex ? this.C_ACCENT : this.C_SUB;
                fArr[i] = this.tvTabs[i].getScaleX();
                fArr2[i] = i == this.tabIndex ? 1.0f : 0.94f;
            }
            i++;
        }
        if (z) {
            final ArgbEvaluator argbEvaluator = new ArgbEvaluator();
            ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(0.0f, 1.0f);
            this.tabColorAnim = valueAnimatorOfFloat;
            valueAnimatorOfFloat.setDuration(190L);
            this.tabColorAnim.setInterpolator(EASE);
            this.tabColorAnim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.tzswitch.zone.MainActivity.40
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator valueAnimator2) {
                    float fFloatValue = ((Float) valueAnimator2.getAnimatedValue()).floatValue();
                    for (int i2 = 0; i2 < length; i2++) {
                        if (MainActivity.this.tvTabs[i2] != null) {
                            MainActivity.this.tvTabs[i2].setTextColor(((Integer) argbEvaluator.evaluate(fFloatValue, Integer.valueOf(iArr[i2]), Integer.valueOf(iArr2[i2]))).intValue());
                            float f = fArr[i2];
                            float f2 = f + ((fArr2[i2] - f) * fFloatValue);
                            MainActivity.this.tvTabs[i2].setScaleX(f2);
                            MainActivity.this.tvTabs[i2].setScaleY(f2);
                        }
                    }
                }
            });
            this.tabColorAnim.start();
            return;
        }
        for (int i2 = 0; i2 < length; i2++) {
            TextView textView2 = this.tvTabs[i2];
            if (textView2 != null) {
                textView2.setTextColor(iArr2[i2]);
                this.tvTabs[i2].setScaleX(fArr2[i2]);
                this.tvTabs[i2].setScaleY(fArr2[i2]);
            }
        }
    }

    private ScrollView buildSettingsPage() {
        String str;
        String str2;
        ScrollView scrollView = new ScrollView(this);
        scrollView.setOverScrollMode(2);
        scrollView.setVerticalScrollBarEnabled(false);
        scrollView.setFillViewport(true);
        scrollView.setClipToPadding(false);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(18), dp(16), dp(18), dp(88));
        scrollView.addView(linearLayout, new ViewGroup.LayoutParams(-1, -2));
        LinearLayout linearLayoutTitleRow = new LinearLayout(this);
        linearLayoutTitleRow.setOrientation(0);
        linearLayoutTitleRow.setGravity(16);
        TzLogoView tzLogoView = new TzLogoView(this);
        LinearLayout.LayoutParams logoLp = new LinearLayout.LayoutParams(dp(34), dp(34));
        logoLp.rightMargin = dp(11);
        linearLayoutTitleRow.addView(tzLogoView, logoLp);
        LinearLayout linearLayoutTitleTexts = new LinearLayout(this);
        linearLayoutTitleTexts.setOrientation(1);
        TextView textViewLabel = label("设置", 23, this.C_TEXT, true);
        textViewLabel.setLetterSpacing(0.02f);
        linearLayoutTitleTexts.addView(textViewLabel);
        TextView textViewLabel2 = label("PREFERENCES · v1.4.2", 9, this.C_SUB, false);
        textViewLabel2.setLetterSpacing(0.13f);
        linearLayoutTitleTexts.addView(textViewLabel2, margin(0, dp(3), 0, 0));
        linearLayoutTitleRow.addView(linearLayoutTitleTexts, new LinearLayout.LayoutParams(-2, -2));
        linearLayout.addView(linearLayoutTitleRow, margin(0, 0, 0, dp(18)));
        linearLayout.addView(groupTitle("视觉效果"));
        LinearLayout linearLayoutGroupCard = groupCard();
        linearLayoutGroupCard.addView(themeModeRow());
        linearLayoutGroupCard.addView(divider());
        linearLayoutGroupCard.addView(rowWithSwitch("震动反馈", "点击与切换时给出触感反馈", TzStore.haptic(this), new OnCheckedChange() { // from class: com.tzswitch.zone.MainActivity.41
            @Override // com.tzswitch.zone.MainActivity.OnCheckedChange
            public void onCheckedChanged(boolean z) {
                TzStore.setHaptic(MainActivity.this, z);
                if (z) {
                    MainActivity mainActivity = MainActivity.this;
                    mainActivity.haptic(mainActivity.rootView);
                }
            }
        }));
        linearLayoutGroupCard.addView(divider());
        linearLayoutGroupCard.addView(accentPicker());
        linearLayoutGroupCard.addView(divider());
        linearLayoutGroupCard.addView(infoRow("当前主题", themeSummary()));
        linearLayout.addView(linearLayoutGroupCard, margin(0, 0, 0, dp(18)));
        linearLayout.addView(groupTitle("语言"));
        LinearLayout linearLayoutGroupCard2 = groupCard();
        linearLayoutGroupCard2.addView(navRow("界面语言", L10n.name(TzStore.appLang(this)), new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.42
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.showLanguageDialog();
            }
        }));
        linearLayout.addView(linearLayoutGroupCard2, margin(0, 0, 0, dp(18)));
        linearLayout.addView(groupTitle("自动检测"));
        LinearLayout linearLayoutGroupCard3 = groupCard();
        linearLayoutGroupCard3.addView(rowWithSwitch("自动检测并切换", "后台常驻检测 ·开启后锁定手动切换", TzStore.ipAuto(this), new OnCheckedChange() { // from class: com.tzswitch.zone.MainActivity.43
            @Override // com.tzswitch.zone.MainActivity.OnCheckedChange
            public void onCheckedChanged(boolean z) {
                MainActivity.this.onIpAutoChanged(z);
            }
        }));
        linearLayoutGroupCard3.addView(divider());
        linearLayoutGroupCard3.addView(navRow("检测方式", detectSummary(), new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.44
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.showDetectModeDialog();
            }
        }));
        linearLayoutGroupCard3.addView(divider());
        linearLayoutGroupCard3.addView(navRow("默认城市", defaultCitySummary(), new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.45
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.showDefaultCityPage();
            }
        }));
        linearLayoutGroupCard3.addView(divider());
        String strIpZone = TzStore.ipZone(this);
        String str3 = "暂无记录";
        if (strIpZone.length() == 0) {
            str = "暂无记录";
        } else {
            str = TzCatalog.name(strIpZone) + " · " + TzCatalog.utcLabel(strIpZone) + " · 上次 " + shortTime(TzStore.ipCheckedAt(this));
        }
        linearLayoutGroupCard3.addView(ipResultRow(str));
        linearLayout.addView(linearLayoutGroupCard3, margin(0, 0, 0, dp(18)));
        linearLayout.addView(groupTitle("时区"));
        LinearLayout linearLayoutGroupCard4 = groupCard();
        linearLayoutGroupCard4.addView(navRow("时区列表", "全部时区 ·按 UTC从早到晚排列", new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.46
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.showTimezoneListPage();
            }
        }));
        linearLayoutGroupCard4.addView(divider());
        linearLayoutGroupCard4.addView(navRow("时间换算", "拖动滑块同时预览所有已选地区时间", new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.47
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.showConverterDialog();
            }
        }));
        linearLayoutGroupCard4.addView(divider());
        int size = TzStore.history(this).size();
        if (size == 0) {
            str2 = "暂无切换记录";
        } else {
            str2 = "最近 " + size + " 条切换记录";
        }
        linearLayoutGroupCard4.addView(navRow("切换记录", str2, new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.48
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.showHistoryDialog();
            }
        }));
        linearLayout.addView(linearLayoutGroupCard4, margin(0, 0, 0, dp(18)));
        linearLayout.addView(groupTitle("通知"));
        LinearLayout linearLayoutGroupCard5 = groupCard();
        linearLayoutGroupCard5.addView(rowWithSwitch("通知栏常驻", "常驻显示当前时区，支持上一个 / 下一个快捷切换", TzStore.notifyBar(this), new OnCheckedChange() { // from class: com.tzswitch.zone.MainActivity.49
            @Override // com.tzswitch.zone.MainActivity.OnCheckedChange
            public void onCheckedChanged(boolean z) {
                MainActivity.this.onNotifyBarChanged(z);
            }
        }));
        linearLayoutGroupCard5.addView(divider());
        linearLayoutGroupCard5.addView(navRow("下拉控制中心磁贴", "无需打开应用，一键轮换常用时区", new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.50
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.requestAddQsTile();
            }
        }));
        linearLayout.addView(linearLayoutGroupCard5, margin(0, 0, 0, dp(18)));
        linearLayout.addView(groupTitle("运行"));
        LinearLayout linearLayoutGroupCard6 = groupCard();
        linearLayoutGroupCard6.addView(backendModeRow());
        linearLayoutGroupCard6.addView(divider());
        linearLayoutGroupCard6.addView(navRow("权限自检", "检查运行模式、权限与日志是否就绪", new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.51
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.showDiagDialog();
            }
        }));
        linearLayoutGroupCard6.addView(divider());
        if (CrashLog.count(this) != 0) {
            str3 = "最近 · " + CrashLog.lastTime(this);
        }
        linearLayoutGroupCard6.addView(navRow("崩溃日志", str3, new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.52
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.showCrashDialog();
            }
        }));
        linearLayoutGroupCard6.addView(divider());
        linearLayoutGroupCard6.addView(navRow("备份与恢复", "通过剪贴板导出或导入地区与偏好设置", new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.53
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.showBackupDialog();
            }
        }));
        linearLayoutGroupCard6.addView(divider());
        linearLayoutGroupCard6.addView(navRow("使用帮助", "首次引导的4步说明", new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.54
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.showOnboarding();
            }
        }));
        linearLayoutGroupCard6.addView(divider());
        linearLayoutGroupCard6.addView(navRow("系统时区设置", "无法切换时手动修改", new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.55
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.openSystemTzSettings();
            }
        }));
        linearLayout.addView(linearLayoutGroupCard6, margin(0, 0, 0, dp(18)));
        linearLayout.addView(groupTitle("关于"));
        LinearLayout linearLayoutGroupCard7 = groupCard();
        linearLayoutGroupCard7.addView(navRow("更新日志", "v1.4.2 与历史版本改动", new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.56
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.showChangelogDialog();
            }
        }));
        linearLayoutGroupCard7.addView(divider());
        linearLayoutGroupCard7.addView(infoRow("版本", "v1.4.2"));
        linearLayoutGroupCard7.addView(divider());
        linearLayoutGroupCard7.addView(infoRow("时区通道", backendDisplayName()));
        linearLayout.addView(linearLayoutGroupCard7, margin(0, 0, 0, dp(18)));
        return scrollView;
    }

    private TextView groupTitle(String str) {
        TextView textViewLabel = label(str, 9, this.C_SUB, false);
        textViewLabel.setLetterSpacing(0.08f);
        textViewLabel.setPadding(dp(6), 0, 0, dp(8));
        return textViewLabel;
    }

    private LinearLayout groupCard() {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        bg(linearLayout, this.C_CARD, this.C_STROKE, 1, 18);
        linearLayout.setPadding(dp(4), dp(4), dp(4), dp(4));
        return linearLayout;
    }

    private View divider() {
        View view = new View(this);
        view.setBackgroundColor(this.C_SOFT_STROKE);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, Math.max(dp(1), 1));
        layoutParams.leftMargin = dp(12);
        layoutParams.rightMargin = dp(12);
        view.setLayoutParams(layoutParams);
        return view;
    }

    private View rowWithSwitch(String str, String str2, boolean z, OnCheckedChange onCheckedChange) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        linearLayout.setPadding(dp(12), fdp(11), dp(12), fdp(11));
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        linearLayout2.addView(label(str, 14, this.C_TEXT, true));
        linearLayout2.addView(label(str2, 9, this.C_SUB, false), margin(0, dp(3), 0, 0));
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(0, -2, 1.0f));
        final ToggleSwitch toggleSwitch = new ToggleSwitch(this);
        toggleSwitch.setChecked(z, false);
        toggleSwitch.setOnCheckedChange(onCheckedChange);
        linearLayout.addView(toggleSwitch, new LinearLayout.LayoutParams(dp(46), dp(26)));
        linearLayout.setOnClickListener(new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.57
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                toggleSwitch.toggle();
            }
        });
        return linearLayout;
    }

    private View navRow(String str, String str2, View.OnClickListener onClickListener) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        linearLayout.setPadding(dp(12), fdp(12), dp(14), fdp(12));
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        linearLayout2.addView(label(str, 14, this.C_TEXT, true));
        linearLayout2.addView(label(str2, 9, this.C_SUB, false), margin(0, dp(3), 0, 0));
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout.addView(labelRaw("›", 18, this.C_SUB, false));
        attachPressBounce(linearLayout, 0.982f);
        linearLayout.setOnClickListener(onClickListener);
        return linearLayout;
    }

    private View infoRow(String str, String str2) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        linearLayout.setPadding(dp(12), dp(12), dp(14), dp(12));
        linearLayout.addView(label(str, 14, this.C_TEXT, true), new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout.addView(label(str2, 10, this.C_SUB, false));
        return linearLayout;
    }

    private View ipResultRow(String str) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        linearLayout.setPadding(dp(12), fdp(12), dp(12), fdp(12));
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        linearLayout2.addView(label("检测结果", 14, this.C_TEXT, true));
        TextView textViewLabel = label(str, 9, this.C_SUB, false);
        this.ipResultValue = textViewLabel;
        linearLayout2.addView(textViewLabel, margin(0, dp(3), 0, 0));
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(0, -2, 1.0f));
        final TextView textViewLabel2 = label("立即检测", 11, this.C_ACCENT, true);
        textViewLabel2.setGravity(17);
        textViewLabel2.setPadding(dp(12), fdp(7), dp(12), fdp(7));
        int i = this.C_ACCENT;
        bg(textViewLabel2, (16777215 & i) | 436207616, i, 1, 14);
        this.ipCheckButton = textViewLabel2;
        textViewLabel2.setOnClickListener(new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.58
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.pop(view);
                MainActivity.this.haptic(view, 3);
                MainActivity.this.checkIpZone(false);
            }
        });
        linearLayout.addView(textViewLabel2);
        linearLayout.setOnClickListener(new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.59
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (MainActivity.this.ipCheckButton == null || MainActivity.this.ipCheckButton.isEnabled()) {
                    MainActivity.this.pop(textViewLabel2);
                    MainActivity.this.haptic(textViewLabel2, 3);
                    MainActivity.this.checkIpZone(false);
                }
            }
        });
        return linearLayout;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setIpCheckBusy(boolean z) {
        TextView textView;
        TextView textView2 = this.ipCheckButton;
        if (textView2 == null) {
            return;
        }
        textView2.setEnabled(!z);
        this.ipCheckButton.setAlpha(z ? 0.6f : 1.0f);
        setTr(this.ipCheckButton, z ? "检测中" : "立即检测");
        if (!z || (textView = this.ipResultValue) == null) {
            return;
        }
        textView.setTextColor(this.C_SUB);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showIpResultSuccess(String str) {
        TextView textView = this.ipResultValue;
        if (textView == null) {
            return;
        }
        setTr(textView, TzCatalog.name(str) + " · " + TzCatalog.utcLabel(str) + " · 上次 " + shortTime(TzStore.ipCheckedAt(this)));
        this.ipResultValue.setTextColor(this.C_OK);
        this.ipResultValue.setAlpha(0.35f);
        this.ipResultValue.animate().alpha(1.0f).setDuration(DUR_SLOW).setInterpolator(EASE).start();
    }

    private String themeSummary() {
        int iThemeMode = TzStore.themeMode(this);
        if (iThemeMode == 0) {
            return "跟随系统 · ".concat(this.dark ? "深色" : "浅色");
        }
        return iThemeMode == 1 ? "浅色" : "深色";
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onThemeModeChanged(int i) {
        int iThemeMode = TzStore.themeMode(this);
        TzStore.setThemeMode(this, i);
        boolean zIsDark = TzStore.isDark(this);
        if (iThemeMode == i && this.dark == zIsDark) {
            return;
        }
        this.dark = zIsDark;
        rebuildAll(true);
    }

    private View themeModeRow() {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(16), dp(14), dp(16), dp(14));
        linearLayout.addView(label("外观模式", 13, this.C_TEXT, true));
        TextView textViewLabel = label("选择界面外观；跟随系统会随系统深色设置自动切换", 9, this.C_SUB, false);
        textViewLabel.setLineSpacing(dp(2), 1.0f);
        linearLayout.addView(textViewLabel, margin(0, dp(3), 0, dp(10)));
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        String[] strArr = {"浅色模式", "深色模式", "跟随系统"};
        int[] iArr = {1, 2, 0};
        int iThemeMode = TzStore.themeMode(this);
        for (int i = 0; i < 3; i++) {
            final int i2 = iArr[i];
            TextView textViewLabel2 = label(strArr[i], 10, this.C_SUB, true);
            textViewLabel2.setGravity(17);
            textViewLabel2.setSingleLine(true);
            textViewLabel2.setEllipsize(TextUtils.TruncateAt.END);
            styleThemeChip(textViewLabel2, iThemeMode == i2);
            attachPressBounce(textViewLabel2, 0.94f);
            textViewLabel2.setOnClickListener(new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.60
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    MainActivity.this.haptic(view, 3);
                    MainActivity.this.onThemeModeChanged(i2);
                }
            });
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, fdp(38), 1.0f);
            if (i > 0) {
                layoutParams.leftMargin = dp(6);
            }
            linearLayout2.addView(textViewLabel2, layoutParams);
        }
        linearLayout.addView(linearLayout2);
        return linearLayout;
    }

    private void styleThemeChip(TextView textView, boolean z) {
        if (textView == null) {
            return;
        }
        textView.setTextColor(z ? this.C_ACCENT : this.C_SUB);
        if (z) {
            GradientDrawable gradientDrawable = new GradientDrawable();
            gradientDrawable.setColor((this.C_ACCENT & 16777215) | 335544320);
            gradientDrawable.setCornerRadius(dp(19));
            textView.setBackground(gradientDrawable);
            return;
        }
        textView.setBackground(null);
    }

    private View accentPicker() {
        String string;
        int i;
        int i2;
        int i3;
        LinearLayout linearLayout = new LinearLayout(this);
        int i4 = 1;
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(16), dp(14), dp(16), dp(14));
        LinearLayout linearLayout2 = new LinearLayout(this);
        int i5 = 0;
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        linearLayout2.addView(label("主题色", 13, this.C_TEXT, true), new LinearLayout.LayoutParams(0, -2, 1.0f));
        boolean z = this.dark;
        int i6 = z ? this.accentDarkIndex : this.accentLightIndex;
        if (i6 < 0 || i6 >= ACCENT_NAME.length) {
            i6 = !z ? 1 : 0;
        }
        int i7 = i6;
        int i8 = z ? this.customDark : this.customLight;
        boolean z2 = this.dark;
        if (i8 != 0) {
            StringBuilder sb = new StringBuilder();
            sb.append(z2 ? "深色 · " : "浅色 · ");
            sb.append(hexOf(i8));
            string = sb.toString();
        } else {
            StringBuilder sb2 = new StringBuilder();
            sb2.append(z2 ? "深色 · " : "浅色 · ");
            sb2.append(ACCENT_NAME[i7]);
            string = sb2.toString();
        }
        linearLayout2.addView(label(string, 10, this.C_SUB, false));
        linearLayout.addView(linearLayout2);
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(0);
        FrameLayout frameLayout = new FrameLayout(this);
        float f = 0.2f;
        bg(frameLayout, i8 != 0 ? blend(this.C_CARD, i8, 0.2f) : this.C_SOFT_FILL, i8 != 0 ? i8 : 0, i8 != 0 ? 2 : 0, 20);
        AccentPicker.SwatchView swatchView = new AccentPicker.SwatchView(this);
        swatchView.color = i8;
        swatchView.plus = i8 == 0;
        frameLayout.addView(swatchView, new FrameLayout.LayoutParams(dp(24), dp(24), 17));
        attachPressBounce(frameLayout, 0.9f);
        frameLayout.setOnClickListener(new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.61
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.haptic(view, 3);
                boolean z3 = MainActivity.this.dark;
                MainActivity mainActivity = MainActivity.this;
                int i9 = z3 ? mainActivity.customDark : mainActivity.customLight;
                MainActivity mainActivity2 = MainActivity.this;
                if (i9 == 0) {
                    mainActivity2.showColorPicker();
                } else {
                    mainActivity2.clearCustomColor();
                }
            }
        });
        linearLayout3.addView(frameLayout, new LinearLayout.LayoutParams(dp(34), dp(34)));
        View view = new View(this);
        view.setBackgroundColor(this.C_SOFT_STROKE);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(dp(1), dp(18));
        layoutParams.leftMargin = dp(4);
        layoutParams.rightMargin = dp(11);
        layoutParams.gravity = 16;
        linearLayout3.addView(view, layoutParams);
        int i9 = 0;
        while (true) {
            int[] iArr = ACCENT_DARK;
            if (i9 < iArr.length) {
                int i10 = this.dark ? iArr[i9] : ACCENT_LIGHT[i9];
                int i11 = (i8 == 0 && i9 == i7) ? i4 : i5;
                final int i12 = i9;
                FrameLayout frameLayout2 = new FrameLayout(this);
                int iBlend = i11 != 0 ? blend(this.C_CARD, i10, f) : this.C_SOFT_FILL;
                int i13 = i11;
                int i14 = i11 != 0 ? i10 : i5;
                if (i13 != 0) {
                    i = i10;
                    i2 = iBlend;
                    i3 = 2;
                } else {
                    i = i10;
                    i2 = iBlend;
                    i3 = i5;
                }
                bg(frameLayout2, i2, i14, i3, 20);
                View view2 = new View(this);
                bg(view2, i, 0, 0, 9);
                frameLayout2.addView(view2, new FrameLayout.LayoutParams(dp(16), dp(16), 17));
                attachPressBounce(frameLayout2, 0.9f);
                frameLayout2.setOnClickListener(new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.62
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view3) {
                        MainActivity.this.haptic(view3, 3);
                        MainActivity.this.onAccentPicked(i12);
                    }
                });
                LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(dp(34), dp(34));
                layoutParams2.rightMargin = dp(7);
                linearLayout3.addView(frameLayout2, layoutParams2);
                i9 = i12 + 1;
                i4 = 1;
                i5 = 0;
                f = 0.2f;
            } else {
                HorizontalScrollView horizontalScrollView = new HorizontalScrollView(this);
                horizontalScrollView.setHorizontalScrollBarEnabled(false);
                horizontalScrollView.setOverScrollMode(2);
                horizontalScrollView.addView(linearLayout3, new FrameLayout.LayoutParams(-2, -2));
                linearLayout.addView(horizontalScrollView, margin(0, dp(12), 0, 0));
                return linearLayout;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onAccentPicked(int i) {
        if (this.dark) {
            this.accentDarkIndex = i;
            this.customDark = 0;
            TzStore.setAccentDark(this, i);
            TzStore.setCustomDark(this, 0);
        } else {
            this.accentLightIndex = i;
            this.customLight = 0;
            TzStore.setAccentLight(this, i);
            TzStore.setCustomLight(this, 0);
        }
        rebuildAll(true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void clearCustomColor() {
        if (this.dark) {
            this.customDark = 0;
            TzStore.setCustomDark(this, 0);
        } else {
            this.customLight = 0;
            TzStore.setCustomLight(this, 0);
        }
        rebuildAll(true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String hexOf(int i) {
        return String.format(Locale.US, "#%06X", Integer.valueOf(i & 16777215));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showColorPicker() {
        String str;
        final Dialog dialog = new Dialog(this);
        dialog.getWindow().getDecorView().setLayoutDirection(0);
        dialog.requestWindowFeature(1);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        bg(linearLayout, this.C_CARD, this.C_STROKE, 1, 24);
        linearLayout.setPadding(dp(20), dp(18), dp(20), dp(16));
        linearLayout.addView(label("自定义主题色", 15, this.C_TEXT, true));
        if (this.dark) {
            str = "仅作用于深色模式 · 点色块上的减号可恢复默认";
        } else {
            str = "仅作用于浅色模式 · 点色块上的减号可恢复默认";
        }
        TextView textViewLabel = label(str, 9, this.C_SUB, false);
        textViewLabel.setLineSpacing(dp(2), 1.0f);
        linearLayout.addView(textViewLabel, margin(0, dp(4), 0, dp(14)));
        final AccentPicker.HsvView hsvView = new AccentPicker.HsvView(this);
        int i = this.dark ? this.customDark : this.customLight;
        if (i == 0) {
            i = this.C_ACCENT;
        }
        hsvView.setColor(i);
        linearLayout.addView(hsvView, new LinearLayout.LayoutParams(-1, dp(196)));
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        final AccentPicker.SwatchView swatchView = new AccentPicker.SwatchView(this);
        swatchView.color = hsvView.color();
        swatchView.plus = false;
        FrameLayout frameLayout = new FrameLayout(this);
        frameLayout.addView(swatchView, new FrameLayout.LayoutParams(dp(26), dp(26), 17));
        linearLayout2.addView(frameLayout, new LinearLayout.LayoutParams(dp(34), dp(34)));
        final TextView textViewLabelRaw = labelRaw(hexOf(hsvView.color()), 11, this.C_SUB, true);
        textViewLabelRaw.setTypeface(Typeface.MONOSPACE);
        linearLayout2.addView(textViewLabelRaw);
        linearLayout.addView(linearLayout2, margin(0, dp(12), 0, dp(14)));
        hsvView.setListener(new AccentPicker.HsvView.Listener() { // from class: com.tzswitch.zone.MainActivity.63
            @Override // com.tzswitch.zone.AccentPicker.HsvView.Listener
            public void onColor(int i2) {
                swatchView.color = i2;
                swatchView.invalidate();
                textViewLabelRaw.setText(MainActivity.this.hexOf(i2));
            }
        });
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(0);
        TextView textViewLabel2 = label("取消", 12, this.C_SUB, true);
        textViewLabel2.setGravity(17);
        textViewLabel2.setPadding(0, dp(11), 0, dp(11));
        bg(textViewLabel2, 0, this.C_STROKE, 1, 14);
        attachPressBounce(textViewLabel2, 0.96f);
        textViewLabel2.setOnClickListener(new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.64
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
        linearLayout3.addView(textViewLabel2, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView textViewLabel3 = label("应用", 12, this.C_ACCENT, true);
        textViewLabel3.setGravity(17);
        textViewLabel3.setPadding(0, dp(11), 0, dp(11));
        int i2 = this.C_ACCENT;
        bg(textViewLabel3, (16777215 & i2) | 436207616, i2, 1, 14);
        attachPressBounce(textViewLabel3, 0.96f);
        textViewLabel3.setOnClickListener(new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.65
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                int iColor = hsvView.color();
                boolean z = MainActivity.this.dark;
                MainActivity mainActivity = MainActivity.this;
                if (z) {
                    mainActivity.customDark = iColor;
                    TzStore.setCustomDark(MainActivity.this, iColor);
                } else {
                    mainActivity.customLight = iColor;
                    TzStore.setCustomLight(MainActivity.this, iColor);
                }
                dialog.dismiss();
                MainActivity.this.rebuildAll(true);
            }
        });
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams.leftMargin = dp(10);
        linearLayout3.addView(textViewLabel3, layoutParams);
        linearLayout.addView(linearLayout3);
        dialog.setContentView(linearLayout);
        dialog.setCanceledOnTouchOutside(true);
        applyDialogWindow(dialog, DIALOG_W);
        dialog.show();
    }

    private View langRow(String str, final String str2, String str3, final Dialog dialog) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        linearLayout.setPadding(dp(12), dp(12), dp(14), dp(12));
        linearLayout.addView(labelRaw(str, 14, this.C_TEXT, str2.equals(str3)), new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout.addView(labelRaw(str2.equals(str3) ? "✓" : "", 13, this.C_ACCENT, true));
        attachPressBounce(linearLayout, 0.98f);
        linearLayout.setOnClickListener(new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.66
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (!str2.equals(TzStore.appLang(MainActivity.this))) {
                    MainActivity.this.haptic(view, 3);
                    TzStore.setAppLang(MainActivity.this, str2);
                    L10n.setLang(str2);
                    MainActivity.this.syncCompanionLanguages();
                    dialog.dismiss();
                    MainActivity.this.rebuildAll(true);
                    return;
                }
                dialog.dismiss();
            }
        });
        return linearLayout;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showLanguageDialog() {
        Dialog dialog = new Dialog(this);
        dialog.getWindow().getDecorView().setLayoutDirection(0);
        dialog.requestWindowFeature(1);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        bg(linearLayout, this.C_CARD, this.C_STROKE, 1, 24);
        linearLayout.setPadding(dp(14), dp(14), dp(14), dp(10));
        linearLayout.addView(dialogHeader("界面语言", "切换后立即生效", dialog), margin(0, 0, 0, dp(12)));
        String strAppLang = TzStore.appLang(this);
        for (int i = 0; i < L10n.LANGS.length; i++) {
            if (i > 0) {
                linearLayout.addView(divider());
            }
            linearLayout.addView(langRow(L10n.name(L10n.LANGS[i]), L10n.LANGS[i], strAppLang, dialog));
        }
        dialog.setContentView(linearLayout);
        dialog.setCanceledOnTouchOutside(true);
        applyDialogWindow(dialog, DIALOG_W);
        dialog.show();
    }

    private String backendDisplayName() {
        int iBackendMode = TzStore.backendMode(this);
        if (iBackendMode == 2) {
            return "Root · su";
        }
        if (iBackendMode == 1) {
            return "Shizuku · shell";
        }
        if (iBackendMode == 3) {
            return "自动回退";
        }
        return "未选择";
    }

    private String backendStatusSummary() {
        int iBackendMode = TzStore.backendMode(this);
        if (iBackendMode == 2) {
            if (this.rootChecking) {
                return "Root 检测中…";
            }
            Boolean bool = this.rootReady;
            if (bool == null) {
                return "Root 待检测";
            }
            return bool.booleanValue() ? "Root 已就绪" : "Root 未授权";
        }
        if (iBackendMode == 1) {
            if (TzBackend.shizukuRunning()) {
                return TzBackend.shizukuGranted() ? "Shizuku 已就绪" : "Shizuku 待授权";
            }
            return "Shizuku 未运行";
        }
        if (iBackendMode == 3) {
            if (TzBackend.shizukuRunning() && TzBackend.shizukuGranted()) {
                return "Shizuku 已就绪";
            }
            if (Boolean.TRUE.equals(this.rootReady)) {
                return "Root 已就绪";
            }
            return "自动回退";
        }
        return "尚未选择运行模式";
    }

    private View backendModeRow() {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(12), fdp(11), dp(12), fdp(11));
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        linearLayout2.addView(label("权限通道", 13, this.C_TEXT, true), new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView textViewLabel = label(backendStatusSummary(), 9, this.C_SUB, false);
        this.backendStatusView = textViewLabel;
        linearLayout2.addView(textViewLabel);
        linearLayout.addView(linearLayout2);
        TextView textViewLabel2 = label("选择 Root、Shizuku 或自动回退，点击立即切换", 9, this.C_SUB, false);
        textViewLabel2.setLineSpacing(dp(2), 1.0f);
        linearLayout.addView(textViewLabel2, margin(0, dp(3), 0, dp(9)));
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(0);
        String[] strArr = {"Root 模式", "Shizuku 模式", "自动回退"};
        int[] iArr = {2, 1, 3};
        int iBackendMode = TzStore.backendMode(this);
        for (int i = 0; i < 3; i++) {
            final int i2 = iArr[i];
            TextView textViewLabel3 = label(strArr[i], 10, this.C_SUB, true);
            textViewLabel3.setGravity(17);
            textViewLabel3.setSingleLine(true);
            textViewLabel3.setEllipsize(TextUtils.TruncateAt.END);
            styleBackendChip(textViewLabel3, iBackendMode == i2);
            attachPressBounce(textViewLabel3, 0.94f);
            textViewLabel3.setOnClickListener(new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.67
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    MainActivity.this.haptic(view, 3);
                    int iBackendMode2 = TzStore.backendMode(MainActivity.this);
                    int i3 = i2;
                    if (iBackendMode2 != i3) {
                        MainActivity.this.selectBackendMode(i3);
                        return;
                    }
                    if (i3 == 2) {
                        MainActivity.this.checkRootAsync(true);
                        return;
                    }
                    if (i3 != 1) {
                        MainActivity.this.checkRootAsync(false);
                        MainActivity.this.refreshStatus();
                        MainActivity mainActivity = MainActivity.this;
                        mainActivity.showBanner(true, "当前为自动回退通道（优先 Shizuku，其次 Root）", mainActivity.C_ACCENT);
                        return;
                    }
                    if (!TzBackend.shizukuRunning()) {
                        MainActivity mainActivity2 = MainActivity.this;
                        mainActivity2.showBanner(true, "Shizuku 服务未运行：请先启动 Shizuku 服务", mainActivity2.C_WARN);
                        return;
                    }
                    boolean zShizukuGranted = TzBackend.shizukuGranted();
                    MainActivity mainActivity3 = MainActivity.this;
                    if (!zShizukuGranted) {
                        mainActivity3.requestShizukuPermission();
                        return;
                    }
                    mainActivity3.showBanner(true, "Shizuku 通道正常 · uid " + TzBackend.shizukuUid(), MainActivity.this.C_ACCENT);
                }
            });
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, fdp(38), 1.0f);
            if (i > 0) {
                layoutParams.leftMargin = dp(6);
            }
            linearLayout3.addView(textViewLabel3, layoutParams);
        }
        linearLayout.addView(linearLayout3);
        return linearLayout;
    }

    private void styleBackendChip(TextView textView, boolean z) {
        textView.setTextColor(z ? this.C_ACCENT : this.C_SUB);
        bg(textView, z ? (this.C_ACCENT & 16777215) | 436207616 : this.C_SOFT_FILL, z ? this.C_ACCENT : this.C_SOFT_STROKE, 1, 12);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r6v0 */
    /* JADX WARN: Type inference failed for: r6v1, types: [boolean, int] */
    /* JADX WARN: Type inference failed for: r6v12 */
    public void showBackendOnboarding() {
        MainActivity mainActivity = this;
        if (mainActivity.backendOnboardingShowing || mainActivity.isFinishing()) {
            return;
        }
        mainActivity.backendOnboardingShowing = true;
        final Dialog dialog = new Dialog(mainActivity);
        dialog.getWindow().getDecorView().setLayoutDirection(0);
        dialog.requestWindowFeature(1);
        LinearLayout linearLayout = new LinearLayout(mainActivity);
        linearLayout.setOrientation(1);
        mainActivity.bg(linearLayout, mainActivity.C_CARD, mainActivity.C_STROKE, 1, 24);
        linearLayout.setPadding(mainActivity.dp(20), mainActivity.dp(18), mainActivity.dp(20), mainActivity.dp(16));
        linearLayout.addView(mainActivity.label("选择运行模式", 18, mainActivity.C_TEXT, true));
        int i = 10;
        TextView textViewLabel = mainActivity.label("首次使用只需选一种；之后可在设置里直接切换", 10, mainActivity.C_SUB, false);
        textViewLabel.setLineSpacing(mainActivity.dp(3), 1.0f);
        linearLayout.addView(textViewLabel, mainActivity.margin(0, mainActivity.dp(6), 0, mainActivity.dp(14)));
        int iBackendMode = TzStore.backendMode(mainActivity) != 0 ? TzStore.backendMode(mainActivity) : 1;
        int i2 = 2;
        if (iBackendMode != 2 && iBackendMode != 1) {
            iBackendMode = 1;
        }
        final int[] iArr = {iBackendMode};
        final LinearLayout[] linearLayoutArr = new LinearLayout[2];
        final TextView[] textViewArr = new TextView[2];
        String[] strArr = {"Root 模式", "Shizuku 模式"};
        String[] strArr2 = {"需要 Root 授权，通过 su 直接写入系统时区。", "需要 Shizuku 服务运行并授权，以 shell 身份写入。"};
        int[] iArr2 = {2, 1};
        LinearLayout linearLayout2 = new LinearLayout(mainActivity);
        linearLayout2.setOrientation(0);
        int i3 = 0;
        MainActivity mainActivity2 = mainActivity;
        while (i3 < i2) {
            int i4 = i3;
            final int i5 = iArr2[i4];
            LinearLayout linearLayout3 = new LinearLayout(mainActivity2);
            linearLayout3.setOrientation(1);
            linearLayout3.setPadding(mainActivity2.dp(12), mainActivity2.dp(12), mainActivity2.dp(12), mainActivity2.dp(i));
            linearLayout3.setClickable(true);
            LinearLayout linearLayout4 = new LinearLayout(mainActivity2);
            linearLayout4.setOrientation(0);
            linearLayout4.setGravity(16);
            ImageView imageView = new ImageView(mainActivity2);
            if (i4 == 0) {
                GradientDrawable gradientDrawable = new GradientDrawable();
                gradientDrawable.setColor((mainActivity2.C_ACCENT & 16777215) | 520093696);
                gradientDrawable.setCornerRadius(mainActivity2.dp(11));
                imageView.setBackground(gradientDrawable);
                imageView.setPadding(mainActivity2.dp(7), mainActivity2.dp(7), mainActivity2.dp(7), mainActivity2.dp(7));
                imageView.setImageResource(R.drawable.ic_wrench);
                imageView.setColorFilter(mainActivity2.C_ACCENT);
            } else {
                imageView.setImageResource(R.drawable.shizuku_icon);
            }
            imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
            linearLayout4.addView(imageView, new LinearLayout.LayoutParams(mainActivity2.fdp(34), mainActivity2.fdp(34)));
            linearLayout4.addView(new View(mainActivity2), new LinearLayout.LayoutParams(0, 1, 1.0f));
            TextView textViewLabelRaw = mainActivity2.labelRaw("", 15, mainActivity2.C_ACCENT, true);
            textViewLabelRaw.setGravity(17);
            linearLayout4.addView(textViewLabelRaw, new LinearLayout.LayoutParams(mainActivity2.fdp(22), mainActivity2.fdp(22)));
            linearLayout3.addView(linearLayout4, new LinearLayout.LayoutParams(-1, mainActivity2.fdp(34)));
            TextView textViewLabel2 = mainActivity2.label(strArr[i4], 12, mainActivity2.C_TEXT, true);
            textViewLabel2.setSingleLine(true);
            linearLayout3.addView(textViewLabel2, mainActivity2.margin(0, mainActivity2.dp(10), 0, 0));
            TextView textViewLabel3 = mainActivity2.label(strArr2[i4], 9, mainActivity2.C_SUB, false);
            textViewLabel3.setLineSpacing(mainActivity2.dp(2), 1.0f);
            linearLayout3.addView(textViewLabel3, mainActivity2.margin(0, mainActivity2.dp(5), 0, 0));
            linearLayoutArr[i4] = linearLayout3;
            textViewArr[i4] = textViewLabelRaw;
            mainActivity2.attachPressBounce(linearLayout3, 0.96f);
            LinearLayout linearLayout5 = linearLayout2;
            MainActivity mainActivity3 = this;
            int[] iArr3 = iArr;
            linearLayout3.setOnClickListener(new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.68
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    MainActivity.this.haptic(view, 3);
                    int[] iArr4 = iArr;
                    int i6 = i5;
                    iArr4[0] = i6;
                    MainActivity.this.styleBackendCard(linearLayoutArr[0], textViewArr[0], i6 == 2);
                    MainActivity.this.styleBackendCard(linearLayoutArr[1], textViewArr[1], i5 == 1);
                }
            });
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, mainActivity3.fdp(176), 1.0f);
            if (i4 > 0) {
                layoutParams.leftMargin = mainActivity3.dp(8);
            }
            linearLayout5.addView(linearLayout3, layoutParams);
            i3 = i4 + 1;
            linearLayout2 = linearLayout5;
            i = 10;
            i2 = 2;
            mainActivity2 = mainActivity3;
        }
        LinearLayout linearLayout6 = linearLayout2;
        final int[] iArr4 = iArr;
        int i6 = i2;
        linearLayout.addView(linearLayout6, mainActivity2.margin(0, mainActivity2.dp(i6), 0, mainActivity2.dp(10)));
        mainActivity2.styleBackendCard(linearLayoutArr[0], textViewArr[0], iArr4[0] == i6);
        mainActivity2.styleBackendCard(linearLayoutArr[1], textViewArr[1], iArr4[0] == 1);
        TextView textViewLabel4 = mainActivity2.label("两种模式只影响写入系统时区的方式，不影响界面功能。", 9, mainActivity2.C_SUB, false);
        textViewLabel4.setLineSpacing(mainActivity2.dp(2), 1.0f);
        linearLayout.addView(textViewLabel4, mainActivity2.margin(0, mainActivity2.dp(2), 0, mainActivity2.dp(12)));
        TextView textViewLabel5 = mainActivity2.label("开始使用", 13, mainActivity2.C_ACCENT, true);
        textViewLabel5.setGravity(17);
        textViewLabel5.setPadding(0, mainActivity2.fdp(12), 0, mainActivity2.fdp(12));
        int i7 = mainActivity2.C_ACCENT;
        mainActivity2.bg(textViewLabel5, (i7 & 16777215) | 436207616, i7, 1, 14);
        mainActivity2.attachPressBounce(textViewLabel5, 0.96f);
        textViewLabel5.setOnClickListener(new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.69
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
                MainActivity.this.selectBackendMode(iArr4[0]);
            }
        });
        linearLayout.addView(textViewLabel5);
        dialog.setContentView(linearLayout);
        dialog.setCanceledOnTouchOutside(false);
        dialog.setCancelable(false);
        dialog.setOnDismissListener(new DialogInterface.OnDismissListener() { // from class: com.tzswitch.zone.MainActivity.70
            @Override // android.content.DialogInterface.OnDismissListener
            public void onDismiss(DialogInterface dialogInterface) {
                MainActivity.this.backendOnboardingShowing = false;
            }
        });
        mainActivity2.applyDialogWindow(dialog, DIALOG_W);
        dialog.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void styleBackendCard(LinearLayout linearLayout, TextView textView, boolean z) {
        if (linearLayout == null || textView == null) {
            return;
        }
        textView.setText(z ? "●" : "○");
        textView.setTextColor(z ? this.C_ACCENT : this.C_SUB);
        bg(linearLayout, z ? (this.C_ACCENT & 16777215) | 436207616 : this.C_INSET, z ? this.C_ACCENT : this.C_SOFT_STROKE, 1, 14);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void selectBackendMode(final int i) {
        TzStore.setBackendMode(this, i);
        TzStore.setOnboarded(this, true);
        TzStore.setAnnouncedVersion(this, VERSION);
        if (i == 2 || i == 3) {
            this.rootReady = null;
            this.rootChecking = false;
        }
        rebuildAll(true);
        this.ui.postDelayed(new Runnable() { // from class: com.tzswitch.zone.MainActivity.71
            @Override // java.lang.Runnable
            public void run() {
                MainActivity.this.refreshStatus();
                int i2 = i;
                if (i2 == 2) {
                    MainActivity.this.checkRootAsync(true);
                    return;
                }
                if (i2 != 1) {
                    MainActivity.this.checkRootAsync(false);
                    MainActivity mainActivity = MainActivity.this;
                    mainActivity.showBanner(true, "已切换到自动回退模式（Shizuku → Root）", mainActivity.C_ACCENT);
                } else {
                    if (!TzBackend.shizukuRunning()) {
                        MainActivity mainActivity2 = MainActivity.this;
                        mainActivity2.showBanner(true, "Shizuku 服务未运行：请先启动 Shizuku 服务", mainActivity2.C_WARN);
                        return;
                    }
                    boolean zShizukuGranted = TzBackend.shizukuGranted();
                    MainActivity mainActivity3 = MainActivity.this;
                    if (!zShizukuGranted) {
                        mainActivity3.requestShizukuPermission();
                    } else {
                        mainActivity3.showBanner(true, "已切换到 Shizuku 模式 · shell 权限", mainActivity3.C_ACCENT);
                    }
                }
            }
        }, 320L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void checkRootAsync(final boolean z) {
        if (this.rootChecking) {
            return;
        }
        this.rootChecking = true;
        refreshStatus();
        this.worker.execute(new Runnable() { // from class: com.tzswitch.zone.MainActivity.72
            @Override // java.lang.Runnable
            public void run() {
                final boolean zRootAvailable = TzBackend.rootAvailable();
                MainActivity.this.ui.post(new Runnable() { // from class: com.tzswitch.zone.MainActivity.72.1
                    @Override // java.lang.Runnable
                    public void run() {
                        MainActivity.this.rootChecking = false;
                        MainActivity.this.rootReady = Boolean.valueOf(zRootAvailable);
                        MainActivity.this.refreshStatus();
                        if (MainActivity.this.diagBox != null) {
                            MainActivity.this.fillDiag(MainActivity.this.diagBox, MainActivity.this.diagSummary);
                        }
                        if (z) {
                            MainActivity mainActivity = MainActivity.this;
                            boolean z2 = zRootAvailable;
                            String str = z2 ? "Root 通道就绪 · su 权限" : "Root 未授权或 su 不可用";
                            MainActivity mainActivity2 = MainActivity.this;
                            mainActivity.showBanner(true, str, z2 ? mainActivity2.C_ACCENT : mainActivity2.C_ERR);
                        }
                    }
                });
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showTimezoneListPage() {
        final Dialog dialog = new Dialog(this);
        dialog.getWindow().getDecorView().setLayoutDirection(0);
        dialog.requestWindowFeature(1);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        bg(linearLayout, this.C_CARD, this.C_STROKE, 1, 24);
        linearLayout.setPadding(dp(14), dp(14), dp(14), dp(10));
        linearLayout.addView(dialogHeader("时区列表", "按 UTC从早到晚排列 · 点一行立即切换", dialog), margin(0, 0, 0, dp(10)));
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        bg(linearLayout2, this.C_INSET, this.C_STROKE, 1, 14);
        linearLayout2.setPadding(dp(12), 0, dp(12), 0);
        EditText editText = new EditText(this);
        editText.setHint(L10n.t("搜索城市 / 时区 ID / UTC，如 +09"));
        editText.setTextDirection(3);
        editText.setHintTextColor(this.C_SUB);
        editText.setTextColor(this.C_TEXT);
        editText.setTextSize(13.0f);
        editText.setSingleLine(true);
        editText.setBackground(null);
        editText.setPadding(0, dp(10), 0, dp(10));
        linearLayout2.addView(editText, new LinearLayout.LayoutParams(-1, -2));
        linearLayout.addView(linearLayout2, margin(0, 0, 0, dp(8)));
        ListView listView = new ListView(this);
        listView.setVerticalScrollBarEnabled(false);
        listView.setDivider(new ColorDrawable(this.C_SOFT_STROKE));
        listView.setDividerHeight(dp(1));
        final TzPickerAdapter tzPickerAdapter = new TzPickerAdapter(TzCatalog.all());
        listView.setAdapter((ListAdapter) tzPickerAdapter);
        editText.addTextChangedListener(new TextWatcher() { // from class: com.tzswitch.zone.MainActivity.73
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable editable) {
                tzPickerAdapter.setQuery(editable.toString());
            }
        });
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.tzswitch.zone.MainActivity.74
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long j) {
                String strIdAt = tzPickerAdapter.idAt(i);
                if (strIdAt == null) {
                    return;
                }
                if (strIdAt.equals(TzBackend.readSystemZone())) {
                    MainActivity.this.showBanner(true, TzCatalog.name(strIdAt) + " 已经是当前时区", MainActivity.this.C_ACCENT);
                    return;
                }
                dialog.dismiss();
                MainActivity.this.switchTo(strIdAt, false, "手动");
            }
        });
        linearLayout.addView(listView, new LinearLayout.LayoutParams(-1, (int) (getResources().getDisplayMetrics().heightPixels * 0.56f)));
        dialog.setContentView(linearLayout);
        dialog.setCanceledOnTouchOutside(true);
        applyDialogWindow(dialog, DIALOG_W);
        dialog.show();
    }

    private String defaultCitySummary() {
        int iDefaultCityCount = TzStore.defaultCityCount(this);
        if (iDefaultCityCount == 0) {
            return "未设置 · 为每个 UTC选择同区城市";
        }
        return "已设置 " + iDefaultCityCount + " 个 UTC偏移";
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showDefaultCityPage() {
        Dialog dialog = new Dialog(this);
        dialog.getWindow().getDecorView().setLayoutDirection(0);
        dialog.requestWindowFeature(1);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        bg(linearLayout, this.C_CARD, this.C_STROKE, 1, 24);
        linearLayout.setPadding(dp(14), dp(14), dp(14), dp(10));
        linearLayout.addView(dialogHeader("默认城市", "点击一行设置；右侧可直接切换", dialog), margin(0, 0, 0, dp(10)));
        ScrollView scrollView = new ScrollView(this);
        scrollView.setVerticalScrollBarEnabled(false);
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        TreeMap<Integer, List<String>> treeMapAllCityGroups = TzCatalog.allCityGroups();
        for (String str : this.zones) {
            int iOffsetMinutes = TzCatalog.offsetMinutes(str);
            List<String> arrayList = treeMapAllCityGroups.get(Integer.valueOf(iOffsetMinutes));
            if (arrayList == null) {
                arrayList = new ArrayList<>();
                treeMapAllCityGroups.put(Integer.valueOf(iOffsetMinutes), arrayList);
            }
            if (!arrayList.contains(str)) {
                arrayList.add(str);
            }
        }
        for (Map.Entry<Integer, List<String>> entry : treeMapAllCityGroups.entrySet()) {
            int iIntValue = entry.getKey().intValue();
            linearLayout2.addView(defaultCityRow(dialog, iIntValue, TzStore.defaultCity(this, iIntValue), entry.getValue()), margin(0, dp(6), 0, 0));
        }
        scrollView.addView(linearLayout2, new LinearLayout.LayoutParams(-1, -2));
        linearLayout.addView(scrollView, new LinearLayout.LayoutParams(-1, (int) (getResources().getDisplayMetrics().heightPixels * 0.62f)));
        dialog.setContentView(linearLayout);
        dialog.setCanceledOnTouchOutside(true);
        applyDialogWindow(dialog, DIALOG_W);
        dialog.show();
    }

    private View defaultCityRow(final Dialog dialog, final int i, final String str, final List<String> list) {
        String str2;
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        linearLayout.setPadding(dp(12), dp(10), dp(10), dp(10));
        bg(linearLayout, this.C_INSET, this.C_SOFT_STROKE, 1, 14);
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        linearLayout2.addView(labelRaw(TzCatalog.utcLabel(i), 14, this.C_TEXT, true));
        if (str.length() > 0) {
            str2 = "默认 · " + TzCatalog.name(str) + " · " + str;
        } else {
            str2 = "未设置 · " + list.size() + " 个同区城市";
        }
        TextView textViewLabel = label(str2, 9, str.length() > 0 ? this.C_ACCENT : this.C_SUB, false);
        textViewLabel.setSingleLine(true);
        textViewLabel.setEllipsize(TextUtils.TruncateAt.END);
        linearLayout2.addView(textViewLabel, margin(0, dp(3), 0, 0));
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView textViewLabel2 = label(str.length() > 0 ? "切换" : "选择", 10, this.C_ACCENT, true);
        textViewLabel2.setPadding(dp(11), dp(6), dp(11), dp(6));
        int i2 = this.C_ACCENT;
        bg(textViewLabel2, (16777215 & i2) | 436207616, i2, 1, 14);
        attachPressBounce(textViewLabel2, 0.93f);
        textViewLabel2.setOnClickListener(new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.75
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
                int length = str.length();
                MainActivity mainActivity = MainActivity.this;
                if (length > 0) {
                    mainActivity.switchTo(str, true, "默认城市");
                } else {
                    mainActivity.showDefaultCityPicker(i, list);
                }
            }
        });
        linearLayout.addView(textViewLabel2);
        linearLayout.setOnClickListener(new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.76
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
                MainActivity.this.showDefaultCityPicker(i, list);
            }
        });
        return linearLayout;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r9v0 */
    /* JADX WARN: Type inference failed for: r9v1, types: [boolean, int] */
    /* JADX WARN: Type inference failed for: r9v4 */
    public void showDefaultCityPicker(final int i, List<String> list) {
        final Dialog dialog = new Dialog(this);
        int i2 = 0;
        dialog.getWindow().getDecorView().setLayoutDirection(0);
        dialog.requestWindowFeature(1);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        bg(linearLayout, this.C_CARD, this.C_STROKE, 1, 24);
        int i3 = 14;
        linearLayout.setPadding(dp(14), dp(14), dp(14), dp(10));
        linearLayout.addView(dialogHeader(TzCatalog.utcLabel(i) + " ·默认城市", "同区共 " + list.size() + " 个城市", dialog), margin(0, 0, 0, dp(10)));
        String strDefaultCity = TzStore.defaultCity(this, i);
        ScrollView scrollView = new ScrollView(this);
        scrollView.setVerticalScrollBarEnabled(false);
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        for (final String str : list) {
            LinearLayout linearLayout3 = new LinearLayout(this);
            linearLayout3.setOrientation(i2);
            linearLayout3.setGravity(16);
            linearLayout3.setPadding(dp(12), dp(9), dp(8), dp(9));
            bg(linearLayout3, this.C_INSET, this.C_SOFT_STROKE, 1, 14);
            LinearLayout linearLayout4 = new LinearLayout(this);
            linearLayout4.setOrientation(1);
            linearLayout4.addView(label(TzCatalog.name(str), i3, this.C_TEXT, true));
            linearLayout4.addView(labelRaw(str, 8, this.C_SUB, false), margin(0, dp(2), 0, 0));
            linearLayout3.addView(linearLayout4, new LinearLayout.LayoutParams(0, -2, 1.0f));
            boolean zEquals = str.equals(strDefaultCity);
            TextView textViewLabel = label(zEquals ? "✓ 默认" : "设为默认", 9, zEquals ? this.C_ACCENT : this.C_SUB, true);
            textViewLabel.setPadding(dp(8), dp(5), dp(8), dp(5));
            bg(textViewLabel, zEquals ? (this.C_ACCENT & 16777215) | 637534208 : this.C_SOFT_FILL, zEquals ? this.C_ACCENT : this.C_SOFT_STROKE, 1, 12);
            textViewLabel.setOnClickListener(new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.77
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    TzStore.setDefaultCity(MainActivity.this, i, str);
                    dialog.dismiss();
                    MainActivity.this.showBanner(true, "已设 " + TzCatalog.utcLabel(i) + " 默认城市为 " + TzCatalog.name(str), MainActivity.this.C_ACCENT);
                    MainActivity.this.refreshCurrentCard(false);
                    MainActivity.this.showDefaultCityPage();
                    if (TzStore.ipAuto(MainActivity.this)) {
                        MainActivity.this.checkIpZone(true);
                    }
                }
            });
            linearLayout3.addView(textViewLabel);
            TextView textViewLabel2 = label("切换", 9, this.C_ACCENT, true);
            textViewLabel2.setPadding(dp(9), dp(5), dp(9), dp(5));
            int i4 = this.C_ACCENT;
            bg(textViewLabel2, (i4 & 16777215) | 436207616, i4, 1, 12);
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
            layoutParams.leftMargin = dp(6);
            textViewLabel2.setOnClickListener(new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.78
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    TzStore.setDefaultCity(MainActivity.this, i, str);
                    dialog.dismiss();
                    MainActivity.this.switchTo(str, true, "默认城市");
                }
            });
            linearLayout3.addView(textViewLabel2, layoutParams);
            linearLayout2.addView(linearLayout3, margin(0, dp(6), 0, 0));
            i2 = 0;
            i3 = 14;
        }
        if (strDefaultCity.length() > 0) {
            TextView textViewLabel3 = label("清除该 UTC的默认城市", 10, this.C_ERR, true);
            textViewLabel3.setGravity(17);
            textViewLabel3.setPadding(0, dp(10), 0, dp(6));
            textViewLabel3.setOnClickListener(new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.79
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    TzStore.setDefaultCity(MainActivity.this, i, "");
                    dialog.dismiss();
                    MainActivity.this.refreshCurrentCard(false);
                    MainActivity.this.showDefaultCityPage();
                }
            });
            linearLayout2.addView(textViewLabel3);
        }
        scrollView.addView(linearLayout2, new LinearLayout.LayoutParams(-1, -2));
        linearLayout.addView(scrollView, new LinearLayout.LayoutParams(-1, (int) (getResources().getDisplayMetrics().heightPixels * 0.62f)));
        dialog.setContentView(linearLayout);
        dialog.setCanceledOnTouchOutside(true);
        applyDialogWindow(dialog, DIALOG_W);
        dialog.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void refreshRestorePill() {
        String str;
        if (this.tvRestorePill == null) {
            return;
        }
        boolean zIpAuto = TzStore.ipAuto(this);
        TextView textView = this.tvRestorePill;
        if (zIpAuto) {
            textView.setVisibility(8);
            return;
        }
        textView.setVisibility(0);
        if (TzStore.hasActiveRestore(this)) {
            long jMax = Math.max(1L, (TzStore.restoreAt(this) - System.currentTimeMillis()) / 1000);
            String strReturnZone = TzStore.returnZone(this);
            if (jMax >= 3600) {
                str = String.format(Locale.US, "%d:%02d:%02d", Long.valueOf(jMax / 3600), Long.valueOf((jMax % 3600) / 60), Long.valueOf(jMax % 60));
            } else {
                str = String.format(Locale.US, "%02d:%02d", Long.valueOf(jMax / 60), Long.valueOf(jMax % 60));
            }
            setTr(this.tvRestorePill, "⏱ " + str + " → " + TzCatalog.name(strReturnZone));
            this.tvRestorePill.setTextColor(this.C_WARN);
            TextView textView2 = this.tvRestorePill;
            int i = this.C_WARN;
            bg(textView2, (16777215 & i) | 436207616, i, 1, 13);
            return;
        }
        setTr(this.tvRestorePill, "⏱ 定时恢复");
        this.tvRestorePill.setTextColor(this.C_SUB);
        bg(this.tvRestorePill, this.C_SOFT_FILL, this.C_SOFT_STROKE, 1, 13);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showRestoreTimerDialog() {
        MainActivity mainActivity = this;
        if (TzStore.ipAuto(mainActivity)) {
            mainActivity.showLockedNotice();
            return;
        }
        final Dialog dialog = new Dialog(mainActivity);
        dialog.getWindow().getDecorView().setLayoutDirection(0);
        boolean z = true;
        dialog.requestWindowFeature(1);
        LinearLayout linearLayout = new LinearLayout(mainActivity);
        linearLayout.setOrientation(1);
        mainActivity.bg(linearLayout, mainActivity.C_CARD, mainActivity.C_STROKE, 1, 24);
        linearLayout.setPadding(mainActivity.dp(18), mainActivity.dp(16), mainActivity.dp(18), mainActivity.dp(14));
        int i = 12;
        linearLayout.addView(mainActivity.dialogHeader("定时自动恢复", "临时切时区后，到期自动切回指定地区", dialog), mainActivity.margin(0, 0, 0, mainActivity.dp(12)));
        int i2 = 11;
        if (TzStore.hasActiveRestore(mainActivity)) {
            String strReturnZone = TzStore.returnZone(mainActivity);
            LinearLayout linearLayout2 = new LinearLayout(mainActivity);
            linearLayout2.setOrientation(1);
            int i3 = mainActivity.C_WARN;
            mainActivity.bg(linearLayout2, (16777215 & i3) | 436207616, i3, 1, 14);
            linearLayout2.setPadding(mainActivity.dp(12), mainActivity.dp(10), mainActivity.dp(12), mainActivity.dp(10));
            linearLayout2.addView(mainActivity.label("已设定恢复目标：" + TzCatalog.name(strReturnZone) + " · " + strReturnZone, 11, mainActivity.C_WARN, true));
            StringBuilder sb = new StringBuilder("将于 ");
            sb.append(mainActivity.shortTime(TzStore.restoreAt(mainActivity)));
            sb.append(" 自动切回");
            linearLayout2.addView(mainActivity.label(sb.toString(), 9, mainActivity.C_SUB, false), mainActivity.margin(0, mainActivity.dp(3), 0, 0));
            linearLayout.addView(linearLayout2, mainActivity.margin(0, 0, 0, mainActivity.dp(12)));
        }
        ArrayList arrayList = new ArrayList();
        String strLastPreviousZone = TzStore.lastPreviousZone(mainActivity);
        String systemZone = TzBackend.readSystemZone();
        if (strLastPreviousZone.length() > 0 && !strLastPreviousZone.equals(systemZone)) {
            arrayList.add(strLastPreviousZone);
        }
        for (String str : mainActivity.zones) {
            if (!str.equals(systemZone) && !arrayList.contains(str)) {
                arrayList.add(str);
            }
        }
        if (arrayList.isEmpty()) {
            arrayList.add("Asia/Shanghai");
            arrayList.add("Asia/Taipei");
            arrayList.add("Asia/Tokyo");
        }
        final String[] strArr = {(String) arrayList.get(0)};
        linearLayout.addView(mainActivity.label("到期恢复至", 10, mainActivity.C_SUB, true), mainActivity.margin(mainActivity.dp(2), 0, 0, mainActivity.dp(6)));
        HorizontalScrollView horizontalScrollView = new HorizontalScrollView(mainActivity);
        horizontalScrollView.setHorizontalScrollBarEnabled(false);
        LinearLayout linearLayout3 = new LinearLayout(mainActivity);
        linearLayout3.setOrientation(0);
        final TextView[] textViewArr = new TextView[arrayList.size()];
        int i4 = 0;
        MainActivity mainActivity2 = mainActivity;
        while (i4 < arrayList.size()) {
            final int fi4 = i4;
            final String str2 = (String) arrayList.get(i4);
            TextView textViewLabel = mainActivity2.label(TzCatalog.name(str2), i2, mainActivity2.C_SUB, z);
            textViewLabel.setPadding(mainActivity2.dp(i), mainActivity2.dp(7), mainActivity2.dp(i), mainActivity2.dp(7));
            textViewArr[i4] = textViewLabel;
            mainActivity2.styleChip(textViewLabel, i4 == 0);
            LinearLayout linearLayout4 = linearLayout3;
            HorizontalScrollView horizontalScrollView2 = horizontalScrollView;
            MainActivity mainActivity3 = this;
            textViewLabel.setOnClickListener(new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.80
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    strArr[0] = str2;
                    MainActivity.this.haptic(view, 3);
                    int i5 = 0;
                    while (true) {
                        TextView[] textViewArr2 = textViewArr;
                        int length = textViewArr2.length;
                        MainActivity mainActivity4 = MainActivity.this;
                        if (i5 < length) {
                            mainActivity4.styleChip(textViewArr2[i5], i5 == fi4);
                            i5++;
                        } else {
                            mainActivity4.pop(view);
                            return;
                        }
                    }
                }
            });
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
            layoutParams.rightMargin = mainActivity3.dp(7);
            linearLayout4.addView(textViewLabel, layoutParams);
            i4++;
            horizontalScrollView = horizontalScrollView2;
            linearLayout3 = linearLayout4;
            z = true;
            i = 12;
            i2 = 11;
            mainActivity2 = mainActivity3;
        }
        HorizontalScrollView horizontalScrollView3 = horizontalScrollView;
        final String[] strArr2 = strArr;
        horizontalScrollView3.addView(linearLayout3);
        linearLayout.addView(horizontalScrollView3, mainActivity2.margin(0, 0, 0, mainActivity2.dp(14)));
        linearLayout.addView(mainActivity2.label("倒计时长", 10, mainActivity2.C_SUB, true), mainActivity2.margin(mainActivity2.dp(2), 0, 0, mainActivity2.dp(8)));
        int[] iArr = {15, 30, 60, 120, 240};
        String[] strArr3 = {"15 分钟", "30 分钟", "1 小时", "2 小时", "4 小时"};
        LinearLayout linearLayout5 = new LinearLayout(mainActivity2);
        linearLayout5.setOrientation(1);
        for (int i5 = 0; i5 < 5; i5++) {
            final int i6 = iArr[i5];
            LinearLayout linearLayout6 = new LinearLayout(mainActivity2);
            linearLayout6.setOrientation(0);
            linearLayout6.setGravity(16);
            linearLayout6.setPadding(mainActivity2.dp(12), mainActivity2.fdp(10), mainActivity2.dp(12), mainActivity2.fdp(10));
            mainActivity2.bg(linearLayout6, mainActivity2.C_INSET, mainActivity2.C_SOFT_STROKE, 1, 13);
            linearLayout6.addView(mainActivity2.label(strArr3[i5], 13, mainActivity2.C_TEXT, true), new LinearLayout.LayoutParams(0, -2, 1.0f));
            linearLayout6.addView(mainActivity2.label("设定", 10, mainActivity2.C_ACCENT, true));
            mainActivity2.attachPressBounce(linearLayout6, 0.97f);
            linearLayout6.setOnClickListener(new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.81
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    MainActivity.this.haptic(view);
                    TzStore.scheduleRestore(MainActivity.this, strArr2[0], i6 * 60000);
                    dialog.dismiss();
                    MainActivity.this.refreshRestorePill();
                    MainActivity.this.showBanner(true, "已设定 " + i6 + " 分钟后自动恢复至 " + TzCatalog.name(strArr2[0]), MainActivity.this.C_ACCENT);
                }
            });
            linearLayout5.addView(linearLayout6, mainActivity2.margin(0, 0, 0, mainActivity2.dp(6)));
        }
        linearLayout.addView(linearLayout5);
        if (TzStore.hasActiveRestore(mainActivity2)) {
            TextView textViewLabel2 = mainActivity2.label("取消当前定时恢复", 12, mainActivity2.C_ERR, true);
            textViewLabel2.setGravity(17);
            textViewLabel2.setPadding(0, mainActivity2.fdp(11), 0, mainActivity2.fdp(11));
            mainActivity2.bg(textViewLabel2, 452489585, mainActivity2.C_ERR, 1, 14);
            mainActivity2.attachPressBounce(textViewLabel2, 0.96f);
            textViewLabel2.setOnClickListener(new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.82
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    TzStore.clearRestore(MainActivity.this);
                    dialog.dismiss();
                    MainActivity.this.refreshRestorePill();
                    MainActivity mainActivity4 = MainActivity.this;
                    mainActivity4.showBanner(true, "已取消定时恢复", mainActivity4.C_SUB);
                }
            });
            linearLayout.addView(textViewLabel2, mainActivity2.margin(0, mainActivity2.dp(6), 0, 0));
        }
        dialog.setContentView(linearLayout);
        dialog.setCanceledOnTouchOutside(true);
        mainActivity2.applyDialogWindow(dialog, DIALOG_W);
        dialog.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showConverterDialog() {
        final Dialog dialog = new Dialog(this);
        dialog.getWindow().getDecorView().setLayoutDirection(0);
        dialog.requestWindowFeature(1);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        bg(linearLayout, this.C_CARD, this.C_STROKE, 1, 24);
        LinearLayout linearLayout2 = linearLayout;
        linearLayout2.setPadding(dp(18), dp(16), dp(18), dp(14));
        linearLayout2.addView(dialogHeader("跨时区时间换算", "拖动时间轴，同步预览各地区对应时刻", dialog), margin(0, 0, 0, dp(10)));
        final String systemZone = TzBackend.readSystemZone().length() > 0 ? TzBackend.readSystemZone() : TimeZone.getDefault().getID();
        Calendar calendar = Calendar.getInstance(tzFor(systemZone));
        final int[] iArr = {(calendar.get(11) * 60) + calendar.get(12)};
        calendar.set(11, 0);
        calendar.set(12, 0);
        calendar.set(13, 0);
        calendar.set(14, 0);
        final long timeInMillis = calendar.getTimeInMillis();
        final TextView textViewLabelRaw = labelRaw("", 20, this.C_ACCENT, true);
        textViewLabelRaw.setTypeface(Typeface.MONOSPACE);
        textViewLabelRaw.setGravity(17);
        linearLayout2.addView(textViewLabelRaw, margin(0, 0, 0, dp(6)));
        TimeScrubberView timeScrubberView = new TimeScrubberView(this);
        timeScrubberView.setMinutes(iArr[0]);
        linearLayout2.addView(timeScrubberView, new LinearLayout.LayoutParams(-1, dp(46)));
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(0);
        String[] strArr = {"−1h", "现在", "+1h", "09:00", "20:00"};
        final ArrayList arrayList = new ArrayList();
        arrayList.add(systemZone);
        for (String str : this.zones) {
            if (!arrayList.contains(str)) {
                arrayList.add(str);
            }
        }
        if (arrayList.size() == 1) {
            String[] strArr2 = {"Asia/Tokyo", "Europe/London", "America/New_York"};
            for (int i = 0; i < 3; i++) {
                String str2 = strArr2[i];
                if (!arrayList.contains(str2)) {
                    arrayList.add(str2);
                }
            }
        }
        final ArrayList arrayList2 = new ArrayList();
        final ArrayList arrayList3 = new ArrayList();
        int i2 = 17;
        TimeScrubberView timeScrubberView2 = timeScrubberView;
        Runnable runnable = new Runnable() { // from class: com.tzswitch.zone.MainActivity.83
            @Override // java.lang.Runnable
            public void run() {
                int i3 = ((iArr[0] % 1440) + 1440) % 1440;
                long j = timeInMillis + (i3 * 60000);
                Date date = new Date(j);
                textViewLabelRaw.setText(String.format(Locale.US, "%s  %02d:%02d", TzCatalog.name(systemZone), Integer.valueOf(i3 / 60), Integer.valueOf(i3 % 60)));
                SimpleDateFormat simpleDateFormat = new SimpleDateFormat("HH:mm", Locale.US);
                for (int i4 = 0; i4 < arrayList.size(); i4++) {
                    String str3 = (String) arrayList.get(i4);
                    simpleDateFormat.setTimeZone(MainActivity.this.tzFor(str3));
                    ((TextView) arrayList2.get(i4)).setText(simpleDateFormat.format(date));
                    int iDayDiff = MainActivity.this.dayDiff(str3, systemZone, j);
                    TextView textView = (TextView) arrayList3.get(i4);
                    if (iDayDiff != 0) {
                        MainActivity.this.setTr(textView, iDayDiff > 0 ? "＋1天" : "−1天");
                        textView.setVisibility(0);
                    } else {
                        textView.setVisibility(8);
                    }
                }
            }
        };
        MainActivity mainActivity = this;
        ArrayList arrayList4 = arrayList3;
        ArrayList arrayList5 = arrayList;
        int[] iArr2 = iArr;
        int i3 = 0;
        while (i3 < 5) {
            ArrayList arrayList6 = arrayList4;
            TextView textViewLabel = mainActivity.label(strArr[i3], 10, i3 == 1 ? mainActivity.C_ACCENT : mainActivity.C_TEXT, true);
            textViewLabel.setGravity(i2);
            textViewLabel.setPadding(0, mainActivity.dp(7), 0, mainActivity.dp(7));
            final int i4 = i3;
            final int[] iArr3 = iArr2;
            final TimeScrubberView timeScrubberView3 = timeScrubberView2;
            mainActivity.bg(textViewLabel, i3 == 1 ? (mainActivity.C_ACCENT & 16777215) | 436207616 : mainActivity.C_SOFT_FILL, i3 == 1 ? mainActivity.C_ACCENT : mainActivity.C_SOFT_STROKE, 1, 10);
            mainActivity.attachPressBounce(textViewLabel, 0.93f);
            final String str3 = systemZone;
            final Runnable runnable2 = runnable;
            View.OnClickListener onClickListener = new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.84
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    MainActivity.this.haptic(view, 3);
                    int i5 = i4;
                    if (i5 == 0) {
                        int[] iArr4 = iArr3;
                        iArr4[0] = (iArr4[0] + 1380) % 1440;
                    } else if (i5 == 1) {
                        Calendar calendar2 = Calendar.getInstance(MainActivity.this.tzFor(str3));
                        iArr3[0] = (calendar2.get(11) * 60) + calendar2.get(12);
                    } else if (i5 == 2) {
                        int[] iArr5 = iArr3;
                        iArr5[0] = (iArr5[0] + 60) % 1440;
                    } else {
                        int[] iArr6 = iArr3;
                        if (i5 == 3) {
                            iArr6[0] = 540;
                        } else {
                            iArr6[0] = 1200;
                        }
                    }
                    timeScrubberView3.setMinutes(iArr3[0]);
                    runnable2.run();
                }
            };
            MainActivity mainActivity2 = this;
            runnable = runnable2;
            textViewLabel.setOnClickListener(onClickListener);
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, 1.0f);
            if (i4 > 0) {
                layoutParams.leftMargin = mainActivity2.dp(5);
            }
            linearLayout3.addView(textViewLabel, layoutParams);
            iArr2 = iArr3;
            timeScrubberView2 = timeScrubberView3;
            i3 = i4 + 1;
            arrayList4 = arrayList6;
            i2 = 17;
            mainActivity = mainActivity2;
        }
        ArrayList arrayList7 = arrayList4;
        int[] iArr4 = iArr2;
        TimeScrubberView timeScrubberView4 = timeScrubberView2;
        linearLayout2.addView(linearLayout3, mainActivity.margin(0, mainActivity.dp(4), 0, mainActivity.dp(10)));
        ScrollView scrollView = new ScrollView(mainActivity);
        scrollView.setVerticalScrollBarEnabled(false);
        LinearLayout linearLayout4 = new LinearLayout(mainActivity);
        linearLayout4.setOrientation(1);
        int i5 = 0;
        while (i5 < arrayList5.size()) {
            final String str4 = (String) arrayList5.get(i5);
            boolean zEquals = str4.equals(systemZone);
            int i6 = i5;
            LinearLayout linearLayout5 = new LinearLayout(mainActivity);
            linearLayout5.setOrientation(0);
            linearLayout5.setGravity(16);
            int[] iArr5 = iArr4;
            TimeScrubberView timeScrubberView5 = timeScrubberView4;
            linearLayout5.setPadding(mainActivity.dp(12), mainActivity.dp(9), mainActivity.dp(12), mainActivity.dp(9));
            ScrollView scrollView2 = scrollView;
            LinearLayout linearLayout6 = linearLayout2;
            Runnable runnable3 = runnable;
            ArrayList arrayList8 = arrayList5;
            mainActivity.bg(linearLayout5, zEquals ? mainActivity.C_CARD_ACTIVE : mainActivity.C_INSET, zEquals ? mainActivity.C_ACCENT : mainActivity.C_SOFT_STROKE, 1, 14);
            LinearLayout linearLayout7 = new LinearLayout(mainActivity);
            linearLayout7.setOrientation(1);
            StringBuilder sb = new StringBuilder();
            sb.append(TzCatalog.name(str4));
            sb.append(zEquals ? " · 当前" : "");
            linearLayout7.addView(mainActivity.label(sb.toString(), 13, zEquals ? mainActivity.C_ACCENT : mainActivity.C_TEXT, true));
            String str5 = systemZone;
            linearLayout7.addView(mainActivity.labelRaw(TzCatalog.utcLabel(str4) + "  " + TzCatalog.relativeOffsetLabel(str4, systemZone, System.currentTimeMillis()), 9, mainActivity.C_SUB, false), mainActivity.margin(0, mainActivity.dp(2), 0, 0));
            linearLayout5.addView(linearLayout7, new LinearLayout.LayoutParams(0, -2, 1.0f));
            TextView textViewLabel2 = mainActivity.label("", 9, mainActivity.C_WARN, true);
            textViewLabel2.setPadding(0, 0, mainActivity.dp(8), 0);
            linearLayout5.addView(textViewLabel2);
            TextView textViewLabelRaw2 = mainActivity.labelRaw("--:--", 16, zEquals ? mainActivity.C_ACCENT : mainActivity.C_TEXT, true);
            textViewLabelRaw2.setTypeface(Typeface.MONOSPACE);
            linearLayout5.addView(textViewLabelRaw2);
            arrayList2.add(textViewLabelRaw2);
            arrayList7.add(textViewLabel2);
            if (!zEquals) {
                mainActivity.attachPressBounce(linearLayout5, 0.97f);
                linearLayout5.setOnClickListener(new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.85
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        dialog.dismiss();
                        MainActivity.this.switchTo(str4, false, "时间换算");
                    }
                });
            }
            linearLayout4.addView(linearLayout5, mainActivity.margin(0, 0, 0, mainActivity.dp(6)));
            i5 = i6 + 1;
            timeScrubberView4 = timeScrubberView5;
            iArr4 = iArr5;
            arrayList5 = arrayList8;
            scrollView = scrollView2;
            runnable = runnable3;
            linearLayout2 = linearLayout6;
        }
        final int[] iArr6 = iArr4;
        final TimeScrubberView timeScrubberView6 = timeScrubberView4;
        ScrollView scrollView3 = scrollView;
        LinearLayout linearLayout8 = linearLayout2;
        final Runnable runnable4 = runnable;
        timeScrubberView6.setOnChangeListener(new TimeScrubberListener() { // from class: com.tzswitch.zone.MainActivity.86
            @Override // com.tzswitch.zone.MainActivity.TimeScrubberListener
            public void onMinutesChanged(int i7, boolean z) {
                if (z && i7 / 60 != iArr6[0] / 60) {
                    MainActivity.this.haptic(timeScrubberView6, 4);
                }
                iArr6[0] = i7;
                runnable4.run();
            }
        });
        runnable4.run();
        scrollView3.addView(linearLayout4, new LinearLayout.LayoutParams(-1, -2));
        linearLayout8.addView(scrollView3, new LinearLayout.LayoutParams(-1, (int) (mainActivity.getResources().getDisplayMetrics().heightPixels * 0.42f)));
        dialog.setContentView(linearLayout8);
        dialog.setCanceledOnTouchOutside(true);
        mainActivity.applyDialogWindow(dialog, DIALOG_W);
        dialog.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showHistoryDialog() {
        List<TzStore.HistoryItem> listHistory = TzStore.history(this);
        if (listHistory.isEmpty()) {
            showBanner(true, "暂无切换记录", this.C_SUB);
            return;
        }
        final Dialog dialog = new Dialog(this);
        dialog.getWindow().getDecorView().setLayoutDirection(0);
        dialog.requestWindowFeature(1);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        bg(linearLayout, this.C_CARD, this.C_STROKE, 1, 24);
        int i = 16;
        linearLayout.setPadding(dp(18), dp(16), dp(18), dp(14));
        int i2 = 10;
        linearLayout.addView(dialogHeader("切换记录", "点击条目可快速切回该地区 · 最多保留 20 条", dialog), margin(0, 0, 0, dp(10)));
        ScrollView scrollView = new ScrollView(this);
        scrollView.setVerticalScrollBarEnabled(false);
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        for (final TzStore.HistoryItem historyItem : listHistory) {
            LinearLayout linearLayout3 = new LinearLayout(this);
            linearLayout3.setOrientation(0);
            linearLayout3.setGravity(i);
            linearLayout3.setPadding(dp(12), dp(i2), dp(12), dp(i2));
            bg(linearLayout3, this.C_INSET, this.C_SOFT_STROKE, 1, 14);
            LinearLayout linearLayout4 = new LinearLayout(this);
            linearLayout4.setOrientation(1);
            linearLayout4.addView(label(historyItem.fromZone.length() > 0 ? TzCatalog.name(historyItem.fromZone) + " → " + TzCatalog.name(historyItem.toZone) : TzCatalog.name(historyItem.toZone), 13, this.C_TEXT, true));
            linearLayout4.addView(label(shortTime(historyItem.at) + " · " + historyItem.toZone, 9, this.C_SUB, false), margin(0, dp(2), 0, 0));
            linearLayout3.addView(linearLayout4, new LinearLayout.LayoutParams(0, -2, 1.0f));
            TextView textViewLabel = label(historyItem.source, 9, this.C_ACCENT, true);
            textViewLabel.setPadding(dp(8), dp(4), dp(8), dp(4));
            bg(textViewLabel, (this.C_ACCENT & 16777215) | 436207616, 0, 0, 10);
            linearLayout3.addView(textViewLabel);
            attachPressBounce(linearLayout3, 0.97f);
            linearLayout3.setOnClickListener(new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.87
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    dialog.dismiss();
                    MainActivity.this.switchTo(historyItem.toZone, false, "切换记录");
                }
            });
            linearLayout2.addView(linearLayout3, margin(0, 0, 0, dp(6)));
            i = 16;
            i2 = 10;
        }
        scrollView.addView(linearLayout2, new LinearLayout.LayoutParams(-1, -2));
        linearLayout.addView(scrollView, new LinearLayout.LayoutParams(-1, (int) (getResources().getDisplayMetrics().heightPixels * 0.48f)));
        LinearLayout linearLayout5 = new LinearLayout(this);
        linearLayout5.setOrientation(0);
        TextView textViewLabel2 = label("清空记录", 12, this.C_ERR, true);
        textViewLabel2.setGravity(17);
        textViewLabel2.setPadding(0, fdp(11), 0, fdp(11));
        bg(textViewLabel2, 452489585, this.C_ERR, 1, 14);
        attachPressBounce(textViewLabel2, 0.96f);
        textViewLabel2.setOnClickListener(new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.88
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                TzStore.clearHistory(MainActivity.this);
                dialog.dismiss();
                MainActivity.this.refreshCurrentCard(false);
                MainActivity.this.rebuildAll();
                MainActivity mainActivity = MainActivity.this;
                mainActivity.showBanner(true, "已清空切换记录", mainActivity.C_SUB);
            }
        });
        linearLayout5.addView(textViewLabel2, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView textViewLabel3 = label("知道了", 12, this.C_ACCENT, true);
        textViewLabel3.setGravity(17);
        textViewLabel3.setPadding(0, fdp(11), 0, fdp(11));
        int i3 = this.C_ACCENT;
        bg(textViewLabel3, (i3 & 16777215) | 436207616, i3, 1, 14);
        attachPressBounce(textViewLabel3, 0.96f);
        textViewLabel3.setOnClickListener(new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.89
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams.leftMargin = dp(10);
        linearLayout5.addView(textViewLabel3, layoutParams);
        linearLayout.addView(linearLayout5, margin(0, dp(10), 0, 0));
        dialog.setContentView(linearLayout);
        dialog.setCanceledOnTouchOutside(true);
        applyDialogWindow(dialog, DIALOG_W);
        dialog.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showBackupDialog() {
        final Dialog dialog = new Dialog(this);
        dialog.getWindow().getDecorView().setLayoutDirection(0);
        dialog.requestWindowFeature(1);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        bg(linearLayout, this.C_CARD, this.C_STROKE, 1, 24);
        linearLayout.setPadding(dp(18), dp(16), dp(18), dp(14));
        linearLayout.addView(dialogHeader("备份与恢复", "包含地区列表、默认城市、主题配色与检测方式", dialog), margin(0, 0, 0, dp(12)));
        TextView textViewLabel = label("导出配置到剪贴板", 13, this.C_ACCENT, true);
        textViewLabel.setGravity(17);
        textViewLabel.setPadding(0, fdp(12), 0, fdp(12));
        int i = this.C_ACCENT;
        bg(textViewLabel, (16777215 & i) | 436207616, i, 1, 14);
        attachPressBounce(textViewLabel, 0.96f);
        textViewLabel.setOnClickListener(new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.90
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                try {
                    ((ClipboardManager) MainActivity.this.getSystemService("clipboard")).setPrimaryClip(ClipData.newPlainText("tz-switch-backup", TzStore.exportConfigJson(MainActivity.this)));
                    MainActivity.this.haptic(view);
                    dialog.dismiss();
                    MainActivity mainActivity = MainActivity.this;
                    mainActivity.showBanner(true, "配置已导出到剪贴板", mainActivity.C_ACCENT);
                } catch (Throwable unused) {
                    MainActivity mainActivity2 = MainActivity.this;
                    mainActivity2.showBanner(true, "导出配置失败", mainActivity2.C_ERR);
                }
            }
        });
        linearLayout.addView(textViewLabel, margin(0, 0, 0, dp(10)));
        TextView textViewLabel2 = label("从剪贴板恢复配置", 13, this.C_TEXT, true);
        textViewLabel2.setGravity(17);
        textViewLabel2.setPadding(0, fdp(12), 0, fdp(12));
        bg(textViewLabel2, this.C_INSET, this.C_STROKE, 1, 14);
        attachPressBounce(textViewLabel2, 0.96f);
        textViewLabel2.setOnClickListener(new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.91
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                try {
                    ClipboardManager clipboardManager = (ClipboardManager) MainActivity.this.getSystemService("clipboard");
                    CharSequence charSequenceCoerceToText = null;
                    ClipData primaryClip = clipboardManager == null ? null : clipboardManager.getPrimaryClip();
                    if (primaryClip != null && primaryClip.getItemCount() > 0) {
                        charSequenceCoerceToText = primaryClip.getItemAt(0).coerceToText(MainActivity.this);
                    }
                    if (charSequenceCoerceToText != null && TzStore.importConfigJson(MainActivity.this, charSequenceCoerceToText.toString())) {
                        MainActivity.this.haptic(view);
                        MainActivity.this.zones.clear();
                        MainActivity.this.zones.addAll(TzStore.load(MainActivity.this));
                        MainActivity mainActivity = MainActivity.this;
                        mainActivity.dark = TzStore.isDark(mainActivity);
                        MainActivity mainActivity2 = MainActivity.this;
                        mainActivity2.accentDarkIndex = TzStore.accentDark(mainActivity2);
                        MainActivity mainActivity3 = MainActivity.this;
                        mainActivity3.accentLightIndex = TzStore.accentLight(mainActivity3);
                        MainActivity mainActivity4 = MainActivity.this;
                        mainActivity4.customDark = TzStore.customDark(mainActivity4);
                        MainActivity mainActivity5 = MainActivity.this;
                        mainActivity5.customLight = TzStore.customLight(mainActivity5);
                        L10n.setLang(TzStore.appLang(MainActivity.this));
                        MainActivity.this.syncCompanionLanguages();
                        dialog.dismiss();
                        MainActivity.this.rebuildAll(true);
                        MainActivity mainActivity6 = MainActivity.this;
                        mainActivity6.showBanner(true, "已成功恢复备份配置", mainActivity6.C_ACCENT);
                        return;
                    }
                    MainActivity mainActivity7 = MainActivity.this;
                    mainActivity7.showBanner(true, "剪贴板中未找到有效配置", mainActivity7.C_WARN);
                } catch (Throwable unused) {
                    MainActivity mainActivity8 = MainActivity.this;
                    mainActivity8.showBanner(true, "剪贴板中未找到有效配置", mainActivity8.C_WARN);
                }
            }
        });
        linearLayout.addView(textViewLabel2);
        dialog.setContentView(linearLayout);
        dialog.setCanceledOnTouchOutside(true);
        applyDialogWindow(dialog, DIALOG_W);
        dialog.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void requestAddQsTile() {
        if (Build.VERSION.SDK_INT >= 33) {
            try {
                StatusBarManager statusBarManager = (StatusBarManager) getSystemService("statusbar");
                if (statusBarManager != null) {
                    statusBarManager.requestAddTileService(new ComponentName(this, (Class<?>) TzTileService.class), L10n.t("时区快切"), Icon.createWithResource(this, R.drawable.ic_stat_tz), getMainExecutor(), new Consumer<Integer>() { // from class: com.tzswitch.zone.MainActivity.92
                        @Override // java.util.function.Consumer
                        public void accept(Integer num) {
                            if (num.intValue() == 2) {
                                MainActivity mainActivity = MainActivity.this;
                                mainActivity.showBanner(true, "已添加到下拉控制中心", mainActivity.C_ACCENT);
                            } else if (num.intValue() == 1) {
                                MainActivity mainActivity2 = MainActivity.this;
                                mainActivity2.showBanner(true, "控制中心已添加该磁贴", mainActivity2.C_ACCENT);
                            }
                        }
                    });
                    return;
                }
            } catch (Throwable unused) {
            }
        }
        showBanner(true, "请下拉控制中心点击编辑，将「时区快切」磁贴拖入面板", this.C_ACCENT);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showOnboarding() {
        final Dialog dialog = new Dialog(this);
        dialog.getWindow().getDecorView().setLayoutDirection(0);
        boolean z = true;
        dialog.requestWindowFeature(1);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        bg(linearLayout, this.C_CARD, this.C_STROKE, 1, 24);
        linearLayout.setPadding(dp(20), dp(18), dp(20), dp(16));
        linearLayout.addView(label("欢迎使用时区快切", 18, this.C_TEXT, true));
        TextView textViewLabelRaw = labelRaw("v1.4.2", 9, this.C_SUB, false);
        textViewLabelRaw.setLetterSpacing(0.08f);
        linearLayout.addView(textViewLabelRaw, margin(0, dp(4), 0, dp(16)));
        String[] strArr = {"点地区卡片即可切换系统时区", "运行模式：在设置里直接切换 Root / Shizuku", "按 IP定位：后台自动检测并切换，开启后锁定手动", "排序与删除：按住 ≡ 拖动，点 × 移除"};
        int i = 0;
        while (i < 4) {
            LinearLayout linearLayout2 = new LinearLayout(this);
            linearLayout2.setOrientation(0);
            linearLayout2.setGravity(48);
            int i2 = i + 1;
            TextView textViewLabelRaw2 = labelRaw(String.valueOf(i2), 10, this.C_ACCENT, z);
            textViewLabelRaw2.setGravity(17);
            int i3 = this.C_ACCENT;
            bg(textViewLabelRaw2, (i3 & 16777215) | 436207616, i3, 1, 10);
            linearLayout2.addView(textViewLabelRaw2, new LinearLayout.LayoutParams(fdp(20), fdp(20)));
            TextView textViewLabel = label(strArr[i], 12, this.C_TEXT, false);
            textViewLabel.setLineSpacing(dp(4), 1.0f);
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, 1.0f);
            layoutParams.leftMargin = dp(10);
            linearLayout2.addView(textViewLabel, layoutParams);
            linearLayout.addView(linearLayout2, margin(0, 0, 0, dp(12)));
            i = i2;
            z = true;
        }
        TextView textViewLabel2 = label("可在设置 →运行 →使用帮助重看", 9, this.C_SUB, false);
        textViewLabel2.setLineSpacing(dp(2), 1.0f);
        linearLayout.addView(textViewLabel2, margin(0, dp(2), 0, dp(12)));
        TextView textViewLabel3 = label("开始使用", 13, this.C_ACCENT, true);
        textViewLabel3.setGravity(17);
        textViewLabel3.setPadding(0, fdp(12), 0, fdp(12));
        int i4 = this.C_ACCENT;
        bg(textViewLabel3, (i4 & 16777215) | 436207616, i4, 1, 14);
        attachPressBounce(textViewLabel3, 0.96f);
        textViewLabel3.setOnClickListener(new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.93
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
        linearLayout.addView(textViewLabel3);
        dialog.setContentView(linearLayout);
        dialog.setCanceledOnTouchOutside(true);
        applyDialogWindow(dialog, DIALOG_W);
        dialog.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showDiagDialog() {
        final Dialog dialog = new Dialog(this);
        dialog.getWindow().getDecorView().setLayoutDirection(0);
        dialog.requestWindowFeature(1);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        bg(linearLayout, this.C_CARD, this.C_STROKE, 1, 24);
        linearLayout.setPadding(dp(18), dp(16), dp(18), dp(14));
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(1);
        linearLayout3.addView(label("权限自检", 17, this.C_TEXT, true));
        final TextView textViewLabel = label("", 9, this.C_SUB, false);
        linearLayout3.addView(textViewLabel, margin(0, dp(3), 0, 0));
        linearLayout2.addView(linearLayout3, new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout2.addView(closeCircle(dialog), new LinearLayout.LayoutParams(fdp(30), fdp(30)));
        linearLayout.addView(linearLayout2, margin(0, 0, 0, dp(8)));
        ScrollView scrollView = new ScrollView(this);
        scrollView.setVerticalScrollBarEnabled(false);
        scrollView.setOverScrollMode(2);
        final LinearLayout linearLayout4 = new LinearLayout(this);
        linearLayout4.setOrientation(1);
        scrollView.addView(linearLayout4, new FrameLayout.LayoutParams(-1, -2));
        linearLayout.addView(scrollView, new LinearLayout.LayoutParams(-1, -2));
        LinearLayout linearLayout5 = new LinearLayout(this);
        linearLayout5.setOrientation(0);
        TextView textViewLabel2 = label("重新检测", 12, this.C_ACCENT, true);
        textViewLabel2.setGravity(17);
        textViewLabel2.setPadding(0, fdp(11), 0, fdp(11));
        int i = this.C_ACCENT;
        bg(textViewLabel2, (16777215 & i) | 436207616, i, 1, 14);
        attachPressBounce(textViewLabel2, 0.96f);
        textViewLabel2.setOnClickListener(new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.94
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.fillDiag(linearLayout4, textViewLabel);
            }
        });
        linearLayout5.addView(textViewLabel2, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView textViewLabel3 = label("知道了", 12, this.C_SUB, true);
        textViewLabel3.setGravity(17);
        textViewLabel3.setPadding(0, fdp(11), 0, fdp(11));
        bg(textViewLabel3, 0, this.C_STROKE, 1, 14);
        attachPressBounce(textViewLabel3, 0.96f);
        textViewLabel3.setOnClickListener(new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.95
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams.leftMargin = dp(10);
        linearLayout5.addView(textViewLabel3, layoutParams);
        linearLayout.addView(linearLayout5, margin(0, dp(12), 0, 0));
        dialog.setContentView(linearLayout);
        dialog.setCanceledOnTouchOutside(true);
        applyDialogWindow(dialog, DIALOG_W);
        dialog.show();
        fillDiag(linearLayout4, textViewLabel);
        this.diagBox = linearLayout4;
        this.diagSummary = textViewLabel;
        dialog.setOnDismissListener(new DialogInterface.OnDismissListener() { // from class: com.tzswitch.zone.MainActivity.96
            @Override // android.content.DialogInterface.OnDismissListener
            public void onDismiss(DialogInterface dialogInterface) {
                MainActivity.this.diagBox = null;
                MainActivity.this.diagSummary = null;
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Removed duplicated region for block: B:102:0x014d  */
    /* JADX WARN: Removed duplicated region for block: B:103:0x015c  */
    /* JADX WARN: Removed duplicated region for block: B:106:0x0161  */
    /* JADX WARN: Removed duplicated region for block: B:107:0x0164  */
    /* JADX WARN: Removed duplicated region for block: B:109:0x0169  */
    /* JADX WARN: Removed duplicated region for block: B:110:0x016c  */
    /* JADX WARN: Removed duplicated region for block: B:113:0x0185  */
    /* JADX WARN: Removed duplicated region for block: B:118:0x019e  */
    /* JADX WARN: Removed duplicated region for block: B:121:0x01b7  */
    /* JADX WARN: Removed duplicated region for block: B:122:0x01c6  */
    /* JADX WARN: Removed duplicated region for block: B:125:0x01e0  */
    /* JADX WARN: Removed duplicated region for block: B:126:0x01e3  */
    /* JADX WARN: Removed duplicated region for block: B:129:0x01ea  */
    /* JADX WARN: Removed duplicated region for block: B:130:0x01ed  */
    /* JADX WARN: Removed duplicated region for block: B:132:0x01f0  */
    /* JADX WARN: Removed duplicated region for block: B:133:0x01f3  */
    /* JADX WARN: Removed duplicated region for block: B:136:0x020c  */
    /* JADX WARN: Removed duplicated region for block: B:137:0x020f  */
    /* JADX WARN: Removed duplicated region for block: B:140:0x0214  */
    /* JADX WARN: Removed duplicated region for block: B:141:0x0217  */
    /* JADX WARN: Removed duplicated region for block: B:143:0x021a  */
    /* JADX WARN: Removed duplicated region for block: B:144:0x021d  */
    /* JADX WARN: Removed duplicated region for block: B:147:0x0236  */
    /* JADX WARN: Removed duplicated region for block: B:148:0x0239  */
    /* JADX WARN: Removed duplicated region for block: B:29:0x005d  */
    /* JADX WARN: Removed duplicated region for block: B:36:0x0073  */
    /* JADX WARN: Removed duplicated region for block: B:46:0x008d  */
    /* JADX WARN: Removed duplicated region for block: B:90:0x011f  */
    /* JADX WARN: Removed duplicated region for block: B:91:0x0121  */
    /* JADX WARN: Removed duplicated region for block: B:92:0x0124  */
    /* JADX WARN: Removed duplicated region for block: B:95:0x0129  */
    /* JADX WARN: Removed duplicated region for block: B:96:0x012c  */
    /* JADX WARN: Removed duplicated region for block: B:98:0x0131  */
    /* JADX WARN: Removed duplicated region for block: B:99:0x0134  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public void fillDiag(LinearLayout linearLayout, TextView textView) {
        linearLayout.removeAllViews();
        boolean zShizukuRunning = TzBackend.shizukuRunning();
        boolean zShizukuGranted = zShizukuRunning && TzBackend.shizukuGranted();
        int iShizukuUid = zShizukuGranted ? TzBackend.shizukuUid() : -1;
        int iBackendMode = TzStore.backendMode(this);
        String systemZone = TzBackend.readSystemZone();
        boolean zZoneOk = systemZone != null && systemZone.length() > 0;
        boolean zNotifOk;
        if (Build.VERSION.SDK_INT >= 33) {
            zNotifOk = checkSelfPermission("android.permission.POST_NOTIFICATIONS") == 0;
        } else {
            zNotifOk = true;
        }
        boolean zBatteryOk = false;
        try {
            PowerManager powerManager = (PowerManager) getSystemService("power");
            if (powerManager != null) {
                zBatteryOk = powerManager.isIgnoringBatteryOptimizations(getPackageName());
            }
        } catch (Throwable unused) {
            zBatteryOk = false;
        }
        boolean zCrashOk = CrashLog.canWrite(this);
        boolean zRootOk = Boolean.TRUE.equals(this.rootReady);
        int iIssues;
        if (iBackendMode == 2) {
            iIssues = zRootOk ? 0 : 1;
        } else if (iBackendMode == 1) {
            iIssues = zShizukuRunning ? 0 : 1;
            if (!zShizukuGranted) {
                iIssues++;
            }
        } else if (iBackendMode == 3) {
            iIssues = !zShizukuGranted ? (zRootOk ? 0 : 1) : 0;
        } else {
            iIssues = 1;
        }
        if (!zZoneOk) {
            iIssues++;
        }
        if (!zNotifOk) {
            iIssues++;
        }
        if (!zBatteryOk) {
            iIssues++;
        }
        if (!zCrashOk) {
            iIssues++;
        }
        if (textView != null) {
            setTr(textView, iIssues == 0 ? "全部正常" : "有项目需要处理");
        }
        linearLayout.addView(diagRow("运行模式", backendDisplayName(), iBackendMode != 0, null, null));
        linearLayout.addView(divider());
        if (iBackendMode == 2 || iBackendMode == 3) {
            String strRoot;
            if (this.rootChecking) {
                strRoot = "检测中";
            } else if (this.rootReady == null) {
                strRoot = "待检测";
            } else if (zRootOk) {
                strRoot = "已授权 · uid 0";
            } else {
                strRoot = "未授权";
            }
            linearLayout.addView(diagRow("Root权限", strRoot, zRootOk, zRootOk ? null : "检测", zRootOk ? null : new Runnable() {
                @Override // java.lang.Runnable
                public void run() {
                    MainActivity.this.checkRootAsync(true);
                }
            }));
            linearLayout.addView(divider());
        }
        if (iBackendMode == 1 || iBackendMode == 3) {
            linearLayout.addView(diagRow("Shizuku服务", zShizukuRunning ? "服务运行中" : "未运行", zShizukuRunning, zShizukuRunning ? null : "打开 Shizuku", zShizukuRunning ? null : new Runnable() {
                @Override // java.lang.Runnable
                public void run() {
                    MainActivity.this.openShizukuApp();
                }
            }));
            linearLayout.addView(divider());
            linearLayout.addView(diagRow("Shizuku授权", zShizukuGranted ? ("已授权 · uid " + iShizukuUid) : "待授权", zShizukuGranted, zShizukuGranted ? null : "去授权", zShizukuGranted ? null : new Runnable() {
                @Override // java.lang.Runnable
                public void run() {
                    MainActivity.this.requestShizukuPermission();
                }
            }));
            linearLayout.addView(divider());
            linearLayout.addView(diagRow("Shell身份", zShizukuGranted ? ("uid " + iShizukuUid + (iShizukuUid == 0 ? " · root" : " · shell")) : "--", zShizukuGranted, null, null));
            linearLayout.addView(divider());
        }
        linearLayout.addView(diagRow("时区读取", zZoneOk ? ("可读取当前时区 · " + systemZone) : "读取失败", zZoneOk, null, null));
        linearLayout.addView(divider());
        linearLayout.addView(diagRow("通知权限", zNotifOk ? "已授予" : "未授予", zNotifOk, zNotifOk ? null : "去开启", zNotifOk ? null : new Runnable() {
            @Override // java.lang.Runnable
            public void run() {
                MainActivity.this.askNotificationPermission();
            }
        }));
        linearLayout.addView(divider());
        linearLayout.addView(diagRow("电池优化白名单", zBatteryOk ? "已忽略" : "未加入", zBatteryOk, zBatteryOk ? null : "去开启", zBatteryOk ? null : new Runnable() {
            @Override // java.lang.Runnable
            public void run() {
                MainActivity.this.requestIgnoreBattery();
            }
        }));
        linearLayout.addView(divider());
        linearLayout.addView(diagRow("日志目录", zCrashOk ? "可写入" : "不可写", zCrashOk, null, null));
    }

    private View diagRow(String str, String str2, boolean z, String str3, final Runnable runnable) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        linearLayout.setPadding(dp(12), fdp(10), dp(12), fdp(10));
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        linearLayout2.addView(label(str, 13, this.C_TEXT, true));
        linearLayout2.addView(label(str2, 9, z ? this.C_SUB : this.C_WARN, false), margin(0, dp(3), 0, 0));
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(0, -2, 1.0f));
        if (z) {
            linearLayout.addView(label("正常", 11, this.C_ACCENT, true));
            return linearLayout;
        }
        if (str3 != null && runnable != null) {
            TextView textViewLabel = label(str3, 11, this.C_ACCENT, true);
            textViewLabel.setPadding(dp(11), fdp(6), dp(11), fdp(6));
            int i = this.C_ACCENT;
            bg(textViewLabel, (16777215 & i) | 436207616, i, 1, 14);
            attachPressBounce(textViewLabel, 0.93f);
            textViewLabel.setOnClickListener(new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.102
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    MainActivity.this.diagPending = true;
                    runnable.run();
                }
            });
            linearLayout.addView(textViewLabel);
            return linearLayout;
        }
        linearLayout.addView(label("需处理", 11, this.C_WARN, true));
        return linearLayout;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void requestShizukuPermission() {
        try {
            Shizuku.requestPermission(REQ_PERMISSION);
            showBanner(true, "已发起授权请求，请在 Shizuku弹窗中允许", this.C_WARN);
        } catch (Throwable th) {
            showBanner(true, "无法请求授权：" + th.getClass().getSimpleName(), this.C_ERR);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void openShizukuApp() {
        try {
            Intent launchIntentForPackage = getPackageManager().getLaunchIntentForPackage(ShizukuProvider.MANAGER_APPLICATION_ID);
            if (launchIntentForPackage == null) {
                throw new IllegalStateException("not installed");
            }
            startActivity(launchIntentForPackage);
        } catch (Throwable unused) {
            showBanner(true, "未找到 Shizuku应用", this.C_WARN);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void openBatterySettings() {
        try {
            Intent intent = new Intent("android.settings.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS");
            intent.setData(Uri.parse("package:" + getPackageName()));
            startActivity(intent);
        } catch (Throwable unused) {
            showBanner(true, "无法打开电池优化设置", this.C_WARN);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showCrashDialog() {
        final String str = CrashLog.read(this);
        if (str.length() == 0) {
            showBanner(true, "暂无崩溃记录", this.C_SUB);
            return;
        }
        CrashLog.markSeen(this);
        final Dialog dialog = new Dialog(this);
        dialog.getWindow().getDecorView().setLayoutDirection(0);
        dialog.requestWindowFeature(1);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        bg(linearLayout, this.C_CARD, this.C_STROKE, 1, 24);
        linearLayout.setPadding(dp(18), dp(16), dp(18), dp(14));
        linearLayout.addView(dialogHeader("崩溃日志", "v1.4.2 · 最多保留3条", dialog), margin(0, 0, 0, dp(10)));
        ScrollView scrollView = new ScrollView(this);
        scrollView.setVerticalScrollBarEnabled(false);
        TextView textViewLabelRaw = labelRaw(str, 9, this.C_SUB, false);
        textViewLabelRaw.setTypeface(Typeface.MONOSPACE);
        textViewLabelRaw.setTextIsSelectable(true);
        textViewLabelRaw.setLineSpacing(dp(3), 1.0f);
        scrollView.addView(textViewLabelRaw, new FrameLayout.LayoutParams(-1, -2));
        linearLayout.addView(scrollView, new LinearLayout.LayoutParams(-1, (int) (getResources().getDisplayMetrics().heightPixels * 0.5f)));
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        TextView textViewLabel = label("复制全部", 12, this.C_ACCENT, true);
        textViewLabel.setGravity(17);
        textViewLabel.setPadding(0, fdp(11), 0, fdp(11));
        int i = this.C_ACCENT;
        bg(textViewLabel, (16777215 & i) | 436207616, i, 1, 14);
        attachPressBounce(textViewLabel, 0.96f);
        textViewLabel.setOnClickListener(new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.103
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                try {
                    ((ClipboardManager) MainActivity.this.getSystemService("clipboard")).setPrimaryClip(ClipData.newPlainText("crash", str));
                    MainActivity mainActivity = MainActivity.this;
                    mainActivity.showBanner(true, "已复制到剪贴板", mainActivity.C_ACCENT);
                } catch (Throwable unused) {
                    MainActivity mainActivity2 = MainActivity.this;
                    mainActivity2.showBanner(true, "复制失败，请手动选择文本", mainActivity2.C_ERR);
                }
            }
        });
        linearLayout2.addView(textViewLabel, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView textViewLabel2 = label("清空", 12, -1750963, true);
        textViewLabel2.setGravity(17);
        textViewLabel2.setPadding(0, fdp(11), 0, fdp(11));
        bg(textViewLabel2, 451233869, -1750963, 1, 14);
        attachPressBounce(textViewLabel2, 0.96f);
        textViewLabel2.setOnClickListener(new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.104
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                CrashLog.clear(MainActivity.this);
                dialog.dismiss();
                MainActivity.this.rebuildAll();
                MainActivity mainActivity = MainActivity.this;
                mainActivity.showBanner(true, "已清空", mainActivity.C_SUB);
            }
        });
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams.leftMargin = dp(10);
        linearLayout2.addView(textViewLabel2, layoutParams);
        linearLayout.addView(linearLayout2, margin(0, dp(12), 0, 0));
        dialog.setContentView(linearLayout);
        dialog.setCanceledOnTouchOutside(true);
        applyDialogWindow(dialog, DIALOG_W);
        dialog.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void openSystemTzSettings() {
        try {
            try {
                startActivity(new Intent("android.settings.DATE_SETTINGS"));
                showBanner(true, "可在系统设置中手动修改时区", this.C_SUB);
            } catch (Throwable unused) {
                showBanner(true, "无法打开系统设置", this.C_WARN);
            }
        } catch (Throwable unused2) {
            startActivity(new Intent("android.settings.SETTINGS"));
            showBanner(true, "可在系统设置中手动修改时区", this.C_SUB);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onNotifyBarChanged(boolean z) {
        TzStore.setNotifyBar(this, z);
        if (z) {
            askNotificationPermission();
            startZoneBar();
        } else {
            stopZoneBar();
        }
    }

    private void startZoneBar() {
        if (!TzStore.notifyBar(this) || TzStore.ipAuto(this)) {
            return;
        }
        try {
            Intent intent = new Intent(this, (Class<?>) ZoneBarService.class);
            if (Build.VERSION.SDK_INT >= 26) {
                startForegroundService(intent);
            } else {
                startService(intent);
            }
        } catch (Throwable th) {
            showBanner(true, "通知栏常驻启动失败：" + th.getClass().getSimpleName(), this.C_WARN);
        }
    }

    private void stopZoneBar() {
        try {
            stopService(new Intent(this, (Class<?>) ZoneBarService.class));
        } catch (Throwable unused) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showSwitchFailDialog(String str, TzBackend.Result result, String str2) {
        String str3;
        final Dialog dialog = new Dialog(this);
        dialog.getWindow().getDecorView().setLayoutDirection(0);
        dialog.requestWindowFeature(1);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        bg(linearLayout, this.C_CARD, this.C_STROKE, 1, 24);
        linearLayout.setPadding(dp(20), dp(18), dp(20), dp(16));
        linearLayout.addView(label("切换失败", 17, this.C_TEXT, true));
        linearLayout.addView(label(TzCatalog.name(str) + " · " + str, 9, this.C_SUB, false), margin(0, dp(4), 0, dp(12)));
        if (str.equals(str2)) {
            str3 = "未能修改系统时区";
        } else {
            str3 = "指令已下发，但系统时区仍为 " + str2;
        }
        TextView textViewLabel = label(str3, 11, this.C_WARN, false);
        textViewLabel.setLineSpacing(dp(3), 1.0f);
        linearLayout.addView(textViewLabel, margin(0, 0, 0, dp(10)));
        linearLayout.addView(label("尝试过的通道：", 9, this.C_SUB, false));
        TextView textViewLabel2 = label(result.detail, 10, this.C_TEXT, false);
        textViewLabel2.setLineSpacing(dp(3), 1.0f);
        ScrollView scrollView = new ScrollView(this);
        scrollView.setVerticalScrollBarEnabled(false);
        scrollView.addView(textViewLabel2, new FrameLayout.LayoutParams(-1, -2));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, (int) (getResources().getDisplayMetrics().heightPixels * 0.28f));
        layoutParams.topMargin = dp(4);
        layoutParams.bottomMargin = dp(12);
        linearLayout.addView(scrollView, layoutParams);
        TextView textViewLabel3 = label(adviceFor(result.code), 10, this.C_ACCENT, false);
        textViewLabel3.setLineSpacing(dp(3), 1.0f);
        linearLayout.addView(textViewLabel3, margin(0, 0, 0, dp(14)));
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        TextView textViewLabel4 = label("权限自检", 12, this.C_ACCENT, true);
        textViewLabel4.setGravity(17);
        textViewLabel4.setPadding(0, fdp(11), 0, fdp(11));
        int i = this.C_ACCENT;
        bg(textViewLabel4, (16777215 & i) | 436207616, i, 1, 14);
        attachPressBounce(textViewLabel4, 0.96f);
        textViewLabel4.setOnClickListener(new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.105
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
                MainActivity.this.showDiagDialog();
            }
        });
        linearLayout2.addView(textViewLabel4, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView textViewLabel5 = label("知道了", 12, this.C_SUB, true);
        textViewLabel5.setGravity(17);
        textViewLabel5.setPadding(0, fdp(11), 0, fdp(11));
        bg(textViewLabel5, 0, this.C_STROKE, 1, 14);
        attachPressBounce(textViewLabel5, 0.96f);
        textViewLabel5.setOnClickListener(new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.106
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams2.leftMargin = dp(10);
        linearLayout2.addView(textViewLabel5, layoutParams2);
        linearLayout.addView(linearLayout2);
        dialog.setContentView(linearLayout);
        dialog.setCanceledOnTouchOutside(true);
        applyDialogWindow(dialog, DIALOG_W);
        dialog.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String adviceFor(int i) {
        if (TzStore.backendMode(this) == 2) {
            if (i == 2) {
                return "Root 未授权：请在 root 管理器中允许本应用使用 su";
            }
            if (i == 3) {
                return "系统拒绝了写入：请确认 su 权限正常，或系统是否禁止修改时区";
            }
            if (i == 4) {
                return "su 超时：请重试，并确认 root 管理器没有拦截";
            }
            return "Root 写入失败：可以在设置 →运行模式切到 Shizuku，或手动修改系统时区";
        }
        if (i == 1) {
            return "Shizuku服务未运行：请在 Shizuku应用中启动服务";
        }
        if (i == 2) {
            return "尚未授权：请在自检里点「去授权」";
        }
        if (i == 3) {
            return "系统拒绝了写入：请确认 Shizuku以 shell身份运行，或系统是否禁止修改时区";
        }
        if (i == 4) {
            return "命令超时：请重试，或确认 Shizuku是否响应缓慢";
        }
        return "未知原因：可以打开系统时区设置手动修改";
    }

    private String shortInterval(int i) {
        if (i == 500) {
            return "0.5s";
        }
        if (i == 1000) {
            return "1s";
        }
        if (i == 3000) {
            return "3s";
        }
        if (i == 5000) {
            return "5s";
        }
        if (i == 10000) {
            return "10s";
        }
        if (i == 30000) {
            return "30s";
        }
        if (i == 60000) {
            return "60s";
        }
        return "2s";
    }

    private String detectSummary() {
        boolean[] zArrDetectFlags = TzStore.detectFlags(this);
        StringBuilder sb = new StringBuilder();
        if (zArrDetectFlags[0]) {
            sb.append("定时检测 ");
            sb.append(shortInterval(TzStore.ipInterval(this)));
        }
        if (zArrDetectFlags[1]) {
            if (sb.length() > 0) {
                sb.append(" + ");
            }
            sb.append("网络检测");
        }
        if (zArrDetectFlags[2]) {
            if (sb.length() > 0) {
                sb.append(" + ");
            }
            sb.append("流量检测");
        }
        if (zArrDetectFlags[3]) {
            if (sb.length() > 0) {
                sb.append(" + ");
            }
            sb.append("VPN检测触发");
        }
        return sb.toString();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void restartIpWatch() {
        if (TzStore.ipAuto(this)) {
            try {
                Intent intent = new Intent(this, (Class<?>) IpWatchService.class);
                if (Build.VERSION.SDK_INT >= 26) {
                    startForegroundService(intent);
                } else {
                    startService(intent);
                }
            } catch (Throwable unused) {
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void animateTimerBox(final View view, boolean z, final int i, final int i2) {
        ValueAnimator valueAnimator = this.detectTimerAnim;
        if (valueAnimator != null) {
            this.detectTimerAnim = null;
            valueAnimator.cancel();
        }
        final LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) view.getLayoutParams();
        if (z) {
            view.setVisibility(0);
            layoutParams.height = -2;
            layoutParams.topMargin = i;
            layoutParams.bottomMargin = i2;
            view.setLayoutParams(layoutParams);
            view.measure(View.MeasureSpec.makeMeasureSpec(Math.max(dp(200), (view.getParent() instanceof View ? ((View) view.getParent()).getWidth() : 0) - dp(20)), 1073741824), View.MeasureSpec.makeMeasureSpec(0, 0));
            final int measuredHeight = view.getMeasuredHeight();
            if (measuredHeight <= 0) {
                view.setAlpha(1.0f);
                return;
            }
            layoutParams.height = 0;
            layoutParams.topMargin = 0;
            layoutParams.bottomMargin = 0;
            view.setLayoutParams(layoutParams);
            view.setAlpha(0.0f);
            ValueAnimator valueAnimatorOfInt = ValueAnimator.ofInt(0, measuredHeight);
            this.detectTimerAnim = valueAnimatorOfInt;
            valueAnimatorOfInt.setDuration(DUR_BASE);
            valueAnimatorOfInt.setInterpolator(EASE);
            valueAnimatorOfInt.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.tzswitch.zone.MainActivity.107
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator valueAnimator2) {
                    int iIntValue = ((Integer) valueAnimator2.getAnimatedValue()).intValue();
                    float f = iIntValue / measuredHeight;
                    layoutParams.height = iIntValue;
                    layoutParams.topMargin = Math.round(i * f);
                    layoutParams.bottomMargin = Math.round(i2 * f);
                    view.setAlpha(f);
                    view.setLayoutParams(layoutParams);
                }
            });
            valueAnimatorOfInt.addListener(new AnimatorListenerAdapter() { // from class: com.tzswitch.zone.MainActivity.108
                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationEnd(Animator animator) {
                    if (MainActivity.this.detectTimerAnim != animator) {
                        return;
                    }
                    MainActivity.this.detectTimerAnim = null;
                    layoutParams.height = -2;
                    layoutParams.topMargin = i;
                    layoutParams.bottomMargin = i2;
                    view.setAlpha(1.0f);
                    view.setLayoutParams(layoutParams);
                }
            });
            valueAnimatorOfInt.start();
            return;
        }
        final int height = view.getHeight();
        if (height <= 0) {
            view.setVisibility(8);
            return;
        }
        ValueAnimator valueAnimatorOfInt2 = ValueAnimator.ofInt(height, 0);
        this.detectTimerAnim = valueAnimatorOfInt2;
        valueAnimatorOfInt2.setDuration(190L);
        valueAnimatorOfInt2.setInterpolator(EASE);
        valueAnimatorOfInt2.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.tzswitch.zone.MainActivity.109
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator2) {
                int iIntValue = ((Integer) valueAnimator2.getAnimatedValue()).intValue();
                float f = iIntValue / height;
                layoutParams.height = iIntValue;
                layoutParams.topMargin = Math.round(i * f);
                layoutParams.bottomMargin = Math.round(i2 * f);
                view.setAlpha(f);
                view.setLayoutParams(layoutParams);
            }
        });
        valueAnimatorOfInt2.addListener(new AnimatorListenerAdapter() { // from class: com.tzswitch.zone.MainActivity.110
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                if (MainActivity.this.detectTimerAnim != animator) {
                    return;
                }
                MainActivity.this.detectTimerAnim = null;
                view.setVisibility(8);
                view.setAlpha(1.0f);
                layoutParams.height = -2;
                layoutParams.topMargin = i;
                layoutParams.bottomMargin = i2;
                view.setLayoutParams(layoutParams);
            }
        });
        valueAnimatorOfInt2.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Multi-variable type inference failed */
    public void showDetectModeDialog() {
        int i;
        int i2;
        LinearLayout.LayoutParams layoutParamsMargin;
        MainActivity mainActivity = this;
        Dialog dialog = new Dialog(mainActivity);
        int i3 = 0;
        dialog.getWindow().getDecorView().setLayoutDirection(0);
        dialog.requestWindowFeature(1);
        LinearLayout linearLayout = new LinearLayout(mainActivity);
        linearLayout.setOrientation(1);
        mainActivity.bg(linearLayout, mainActivity.C_CARD, mainActivity.C_STROKE, 1, 24);
        linearLayout.setPadding(mainActivity.dp(18), mainActivity.dp(16), mainActivity.dp(18), mainActivity.dp(14));
        linearLayout.addView(mainActivity.dialogHeader("检测方式", "可多选，至少保留一种", dialog), mainActivity.margin(0, 0, 0, mainActivity.dp(10)));
        boolean[] zArrDetectFlags = TzStore.detectFlags(mainActivity);
        int[] iArr = {TzStore.ipInterval(mainActivity)};
        boolean[] zArr = {false};
        String[] strArr = {"定时检测", "网络检测", "流量检测", "VPN检测触发"};
        String[] strArr2 = {"每隔固定时间查询公网 IP", "Wi-Fi /移动网络切换时检测", "数据流量累计变化超过 1 MB 时检测", "VPN连接或断开时检测"};
        LinearLayout linearLayout2 = new LinearLayout(mainActivity);
        linearLayout2.setOrientation(1);
        mainActivity.bg(linearLayout2, mainActivity.C_INSET, mainActivity.C_SOFT_STROKE, 1, 12);
        linearLayout2.setPadding(mainActivity.dp(10), mainActivity.fdp(9), mainActivity.dp(10), mainActivity.fdp(9));
        linearLayout2.addView(mainActivity.label("检测间隔", 10, mainActivity.C_SUB, true), mainActivity.margin(0, 0, 0, mainActivity.dp(6)));
        int i4 = 8;
        final int[] iArr2 = {500, 1000, TzStore.IP_INTERVAL_DEFAULT, 3000, 5000, 10000, 30000, 60000};
        int[] iArr3 = iArr;
        final TextView[] textViewArr = new TextView[8];
        int i5 = 0;
        MainActivity mainActivity2 = mainActivity;
        while (true) {
            i = 2;
            int i6 = 4;
            if (i5 >= 2) {
                break;
            }
            LinearLayout linearLayout3 = new LinearLayout(mainActivity2);
            linearLayout3.setOrientation(i3);
            int i7 = i3;
            MainActivity mainActivity3 = mainActivity2;
            while (i3 < i6) {
                final int i8 = (i5 * 4) + i3;
                LinearLayout linearLayout4 = linearLayout2;
                final TextView textViewLabelRaw = mainActivity3.labelRaw(mainActivity3.shortInterval(iArr2[i8]), 10, mainActivity3.C_SUB, true);
                textViewLabelRaw.setGravity(17);
                textViewArr[i8] = textViewLabelRaw;
                mainActivity3.styleChip(textViewLabelRaw, iArr3[i7] == iArr2[i8]);
                final boolean[] zArr2 = zArr;
                final int[] iArr4 = iArr3;
                Dialog dialog2 = dialog;
                MainActivity mainActivity4 = this;
                textViewLabelRaw.setOnClickListener(new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.111
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        iArr4[0] = iArr2[i8];
                        zArr2[0] = true;
                        MainActivity.this.haptic(view, 3);
                        int i9 = 0;
                        while (true) {
                            TextView[] textViewArr2 = textViewArr;
                            int length = textViewArr2.length;
                            MainActivity mainActivity5 = MainActivity.this;
                            if (i9 < length) {
                                mainActivity5.styleChip(textViewArr2[i9], iArr2[i9] == iArr4[0]);
                                i9++;
                            } else {
                                mainActivity5.pop(textViewLabelRaw);
                                return;
                            }
                        }
                    }
                });
                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(i7, mainActivity4.fdp(32), 1.0f);
                if (i3 > 0) {
                    layoutParams.leftMargin = mainActivity4.dp(5);
                }
                linearLayout3.addView(textViewLabelRaw, layoutParams);
                i3++;
                iArr3 = iArr4;
                linearLayout2 = linearLayout4;
                dialog = dialog2;
                i4 = 8;
                zArr = zArr2;
                i6 = 4;
                i7 = 0;
                mainActivity3 = mainActivity4;
            }
            LinearLayout linearLayout5 = linearLayout2;
            int i9 = i4;
            boolean[] zArr3 = zArr;
            Dialog dialog3 = dialog;
            int[] iArr5 = iArr3;
            if (i5 == 0) {
                i2 = 0;
                layoutParamsMargin = mainActivity3.margin(0, 0, 0, mainActivity3.dp(4));
            } else {
                i2 = 0;
                layoutParamsMargin = mainActivity3.margin(0, 0, 0, 0);
            }
            linearLayout5.addView(linearLayout3, layoutParamsMargin);
            i5++;
            i3 = i2;
            iArr3 = iArr5;
            linearLayout2 = linearLayout5;
            dialog = dialog3;
            i4 = i9;
            zArr = zArr3;
            mainActivity2 = mainActivity3;
        }
        LinearLayout linearLayout6 = linearLayout2;
        int i10 = i4;
        final boolean[] zArr4 = zArr;
        final Dialog dialog4 = dialog;
        int i11 = i3;
        final int[] iArr6 = iArr3;
        linearLayout6.setVisibility(zArrDetectFlags[i11] ? i11 : i10);
        int i12 = 4;
        final TextView[] textViewArr2 = new TextView[4];
        int i13 = i11;
        MainActivity mainActivity5 = mainActivity2;
        while (i13 < i12) {
            final int fi13 = i13;
            LinearLayout linearLayout7 = new LinearLayout(mainActivity5);
            linearLayout7.setOrientation(i11);
            linearLayout7.setGravity(16);
            linearLayout7.setPadding(mainActivity5.dp(12), mainActivity5.fdp(9), mainActivity5.dp(12), mainActivity5.fdp(9));
            LinearLayout linearLayout8 = new LinearLayout(mainActivity5);
            linearLayout8.setOrientation(1);
            linearLayout8.addView(mainActivity5.label(strArr[i13], 13, mainActivity5.C_TEXT, true));
            TextView textViewLabel = mainActivity5.label(strArr2[i13], 9, mainActivity5.C_SUB, false);
            textViewLabel.setLineSpacing(mainActivity5.dp(i), 1.0f);
            linearLayout8.addView(textViewLabel, mainActivity5.margin(0, mainActivity5.dp(3), 0, 0));
            linearLayout7.addView(linearLayout8, new LinearLayout.LayoutParams(0, -2, 1.0f));
            TextView textViewLabelRaw2 = mainActivity5.labelRaw("", 12, mainActivity5.C_TEXT, true);
            textViewLabelRaw2.setGravity(17);
            textViewArr2[i13] = textViewLabelRaw2;
            mainActivity5.styleCheckBox(textViewLabelRaw2, zArrDetectFlags[i13]);
            linearLayout7.addView(textViewLabelRaw2, new LinearLayout.LayoutParams(mainActivity5.fdp(22), mainActivity5.fdp(22)));
            final LinearLayout linearLayout9 = linearLayout6;
            final boolean[] zArr5 = zArrDetectFlags;
            MainActivity mainActivity6 = this;
            linearLayout6 = linearLayout9;
            linearLayout7.setOnClickListener(new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.112
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    int i14 = 0;
                    for (boolean z : zArr5) {
                        if (z) {
                            i14++;
                        }
                    }
                    boolean[] zArr6 = zArr5;
                    int i15 = fi13;
                    boolean z2 = zArr6[i15];
                    if (!z2 || i14 > 1) {
                        zArr6[i15] = !z2;
                        zArr4[0] = true;
                        MainActivity.this.haptic(view, 3);
                        MainActivity mainActivity7 = MainActivity.this;
                        TextView[] textViewArr3 = textViewArr2;
                        int i16 = fi13;
                        mainActivity7.styleCheckBox(textViewArr3[i16], zArr5[i16]);
                        if (fi13 == 0) {
                            MainActivity mainActivity8 = MainActivity.this;
                            mainActivity8.animateTimerBox(linearLayout9, zArr5[0], mainActivity8.dp(1), MainActivity.this.dp(6));
                        }
                        MainActivity.this.pop(textViewArr2[fi13]);
                    }
                }
            });
            linearLayout.addView(linearLayout7, mainActivity6.margin(0, 0, 0, mainActivity6.dp(1)));
            if (i13 == 0) {
                linearLayout.addView(linearLayout6, mainActivity6.margin(mainActivity6.dp(10), mainActivity6.dp(1), mainActivity6.dp(10), mainActivity6.dp(6)));
            }
            i13++;
            zArrDetectFlags = zArr5;
            i11 = 0;
            i12 = 4;
            i = 2;
            mainActivity5 = mainActivity6;
        }
        final boolean[] zArr6 = zArrDetectFlags;
        TextView textViewLabel2 = mainActivity5.label("完成", 12, mainActivity5.C_ACCENT, true);
        textViewLabel2.setGravity(17);
        textViewLabel2.setPadding(0, mainActivity5.fdp(11), 0, mainActivity5.fdp(11));
        int i14 = mainActivity5.C_ACCENT;
        mainActivity5.bg(textViewLabel2, (16777215 & i14) | 436207616, i14, 1, 14);
        mainActivity5.attachPressBounce(textViewLabel2, 0.96f);
        textViewLabel2.setOnClickListener(new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.113
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (zArr4[0]) {
                    MainActivity mainActivity7 = MainActivity.this;
                    boolean[] zArr7 = zArr6;
                    TzStore.setDetectFlags(mainActivity7, zArr7[0], zArr7[1], zArr7[2], zArr7[3]);
                    TzStore.setIpInterval(MainActivity.this, iArr6[0]);
                    MainActivity.this.restartIpWatch();
                    dialog4.dismiss();
                    MainActivity.this.rebuildAll(true);
                    MainActivity mainActivity8 = MainActivity.this;
                    mainActivity8.showBanner(true, "已更新检测方式", mainActivity8.C_ACCENT);
                    return;
                }
                dialog4.dismiss();
            }
        });
        linearLayout.addView(textViewLabel2, margin(0, dp(10), 0, 0));
        dialog4.setContentView(linearLayout);
        dialog4.setCanceledOnTouchOutside(true);
        applyDialogWindow(dialog4, DIALOG_W);
        dialog4.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void styleCheckBox(TextView textView, boolean z) {
        textView.setText(z ? "✓" : "");
        textView.setTextColor(z ? -1 : 0);
        bg(textView, z ? this.C_ACCENT : 0, z ? this.C_ACCENT : this.C_STROKE, 1, 6);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void styleChip(TextView textView, boolean z) {
        textView.setTextColor(z ? this.C_ACCENT : this.C_SUB);
        bg(textView, z ? (this.C_ACCENT & 16777215) | 436207616 : this.C_SOFT_FILL, z ? this.C_ACCENT : this.C_SOFT_STROKE, 1, 10);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void pop(View view) {
        view.animate().cancel();
        view.setScaleX(DIALOG_W);
        view.setScaleY(DIALOG_W);
        view.animate().scaleX(1.0f).scaleY(1.0f).setDuration(DUR_FAST).setInterpolator(SPRING).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void rebuildAll() {
        rebuildAll(false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void rebuildAll(boolean z) {
        View view;
        if (!z || (view = this.rootView) == null) {
            rebuildAllNow(false);
            return;
        }
        final int i = this.rebuildSeq + 1;
        this.rebuildSeq = i;
        view.animate().cancel();
        this.rootView.animate().alpha(0.0f).setDuration(110L).setInterpolator(EASE).withEndAction(new Runnable() { // from class: com.tzswitch.zone.MainActivity.114
            @Override // java.lang.Runnable
            public void run() {
                if (i != MainActivity.this.rebuildSeq) {
                    return;
                }
                MainActivity.this.rebuildAllNow(true);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void rebuildAllNow() {
        rebuildAllNow(false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void rebuildAllNow(final boolean fadeIn) {
        this.rebuildSeq++;
        this.ui.removeCallbacks(this.bannerTick);
        int i = this.tabIndex;
        ScrollView scrollView = this.timeScroll;
        final int scrollY = scrollView == null ? 0 : scrollView.getScrollY();
        ScrollView scrollView2 = this.settingsScroll;
        final int scrollY2 = scrollView2 == null ? 0 : scrollView2.getScrollY();
        applyPalette();
        setContentView(buildRoot());
        if (fadeIn && this.rootView != null) {
            this.rootView.setAlpha(0.0f);
        }
        rebuildList(false);
        refreshClocks();
        refreshStatus();
        refreshCurrentCard(false);
        refreshHighlight(false);
        refreshRestorePill();
        setTabImmediate(i);
        final View targetRoot = this.rootView;
        if (targetRoot != null) {
            targetRoot.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() { // from class: com.tzswitch.zone.MainActivity.115
                @Override // android.view.ViewTreeObserver.OnPreDrawListener
                public boolean onPreDraw() {
                    ViewTreeObserver vto = targetRoot.getViewTreeObserver();
                    if (vto.isAlive()) {
                        vto.removeOnPreDrawListener(this);
                    }
                    if (MainActivity.this.timeScroll != null) {
                        MainActivity.this.timeScroll.scrollTo(0, scrollY);
                    }
                    if (MainActivity.this.settingsScroll != null) {
                        MainActivity.this.settingsScroll.scrollTo(0, scrollY2);
                    }
                    if (MainActivity.this.capsule != null && MainActivity.this.navIndicator != null && MainActivity.this.capsule.getWidth() > 0) {
                        MainActivity.this.navIndicator.setTranslationX(((MainActivity.this.capsule.getWidth() - MainActivity.this.dp(8)) / 2.0f) * MainActivity.this.tabIndex);
                    }
                    if (fadeIn && MainActivity.this.rootView == targetRoot) {
                        targetRoot.animate().alpha(1.0f).setDuration(175L).setInterpolator(MainActivity.EASE).start();
                    }
                    return true;
                }
            });
        }
    }

    private void updateListTitle() {
        String str;
        TextView textView = this.tvListTitle;
        if (textView == null) {
            return;
        }
        if (this.zones.isEmpty()) {
            str = "地区列表 0 / 12";
        } else {
            str = "地区列表 " + this.zones.size() + " / 12 ·≡ 排序 · × 移除";
        }
        setTr(textView, str);
    }

    private void rebuildList(boolean z) {
        List<String> list;
        DragListBox dragListBox = this.listBox;
        if (dragListBox == null) {
            return;
        }
        dragListBox.setTopChild(null);
        this.listBox.removeAllViews();
        this.cardViews.clear();
        this.timeViews.clear();
        this.badgeViews.clear();
        this.relViews.clear();
        this.dayViews.clear();
        this.dstViews.clear();
        this.cardColorAnims.clear();
        int i = 0;
        while (true) {
            int size = this.zones.size();
            list = this.zones;
            if (i >= size) {
                break;
            }
            View viewBuildCard = buildCard(list.get(i));
            this.listBox.addView(viewBuildCard, margin(0, 0, 0, dp(8)));
            this.cardViews.add(viewBuildCard);
            i++;
        }
        if (list.isEmpty()) {
            addEmptyHint();
        }
        updateListTitle();
        refreshHighlight(false);
        refreshClocks();
        if (z) {
            animateListIn();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void addEmptyHint() {
        TextView textViewLabel = label("这里什么都没有", 12, this.C_SUB, false);
        textViewLabel.setGravity(17);
        textViewLabel.setPadding(0, fdp(26), 0, fdp(26));
        this.listBox.addView(textViewLabel, margin(0, dp(2), 0, dp(6)));
    }

    private void animateListIn() {
        int iMin = Math.min(this.cardViews.size(), 12);
        for (int i = 0; i < iMin; i++) {
            View view = this.cardViews.get(i);
            view.animate().cancel();
            view.setAlpha(0.0f);
            view.setTranslationY(dp(14));
            view.setScaleX(0.982f);
            view.setScaleY(0.982f);
            view.animate().alpha(1.0f).translationY(0.0f).scaleX(1.0f).scaleY(1.0f).setDuration(245L).setStartDelay(Math.min(i, 8) * 26).setInterpolator(EASE).start();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showAddDialog() {
        if (this.zones.size() >= 12) {
            showBanner(true, "已达上限 12 个地区，请先移除再添加", this.C_WARN);
            return;
        }
        final Dialog dialog = new Dialog(this);
        dialog.getWindow().getDecorView().setLayoutDirection(0);
        dialog.requestWindowFeature(1);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        bg(linearLayout, this.C_CARD, this.C_STROKE, 1, 24);
        int i = 10;
        linearLayout.setPadding(dp(18), dp(16), dp(18), dp(10));
        linearLayout.addView(dialogHeader("添加地区", "最多 12 个 · 已选 " + this.zones.size() + " 个", dialog), margin(0, 0, 0, dp(12)));
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        bg(linearLayout2, this.C_INSET, this.C_STROKE, 1, 14);
        linearLayout2.setPadding(dp(13), 0, dp(13), 0);
        EditText editText = new EditText(this);
        editText.setHint(L10n.t("搜索城市 / 时区 ID / UTC，如 +09"));
        editText.setTextDirection(3);
        editText.setHintTextColor(this.C_SUB);
        editText.setTextColor(this.C_TEXT);
        editText.setTextSize(13.0f);
        editText.setSingleLine(true);
        editText.setBackground(null);
        int i2 = 11;
        editText.setPadding(0, dp(11), 0, dp(11));
        linearLayout2.addView(editText, new LinearLayout.LayoutParams(-1, -2));
        linearLayout.addView(linearLayout2, margin(0, 0, 0, dp(10)));
        HorizontalScrollView horizontalScrollView = new HorizontalScrollView(this);
        horizontalScrollView.setHorizontalScrollBarEnabled(false);
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(0);
        String[] strArr = {"Asia/Taipei", "Asia/Tokyo", "Asia/Seoul", "Asia/Singapore", "Asia/Bangkok", "Asia/Dubai", "Europe/London", "Europe/Paris", "America/New_York", "America/Los_Angeles"};
        int i3 = 0;
        while (i3 < i) {
            final String str = strArr[i3];
            boolean zContains = this.zones.contains(str);
            TextView textViewLabel = label(TzCatalog.name(str), i2, zContains ? this.C_STROKE : this.C_ACCENT, false);
            textViewLabel.setPadding(dp(12), dp(7), dp(12), dp(7));
            LinearLayout linearLayout4 = linearLayout3;
            bg(textViewLabel, zContains ? this.C_SOFT_FILL : (this.C_ACCENT & 16777215) | 436207616, zContains ? this.C_STROKE : (this.C_ACCENT & 16777215) | 1073741824, 1, 20);
            textViewLabel.setHapticFeedbackEnabled(false);
            attachPressBounce(textViewLabel, 0.93f);
            textViewLabel.setOnClickListener(new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.116
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    boolean zContains2 = MainActivity.this.zones.contains(str);
                    MainActivity mainActivity = MainActivity.this;
                    if (!zContains2) {
                        mainActivity.addZone(str);
                        dialog.dismiss();
                    } else {
                        Toast.makeText(mainActivity, TzCatalog.name(str) + L10n.t(" 已在列表中"), 0).show();
                    }
                }
            });
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
            layoutParams.rightMargin = dp(8);
            linearLayout4.addView(textViewLabel, layoutParams);
            linearLayout3 = linearLayout4;
            i = 10;
            i2 = 11;
            i3++;
            horizontalScrollView = horizontalScrollView;
        }
        HorizontalScrollView horizontalScrollView2 = horizontalScrollView;
        horizontalScrollView2.addView(linearLayout3);
        linearLayout.addView(horizontalScrollView2, margin(0, 0, 0, dp(6)));
        int iMin = Math.min(dp(358), (int) (getResources().getDisplayMetrics().heightPixels * 0.42f));
        ListView listView = new ListView(this);
        listView.setVerticalScrollBarEnabled(false);
        listView.setDivider(new ColorDrawable(this.C_SOFT_STROKE));
        listView.setDividerHeight(dp(1));
        final TzPickerAdapter tzPickerAdapter = new TzPickerAdapter(TzCatalog.all());
        listView.setAdapter((ListAdapter) tzPickerAdapter);
        linearLayout.addView(listView, new LinearLayout.LayoutParams(-1, iMin));
        editText.addTextChangedListener(new TextWatcher() { // from class: com.tzswitch.zone.MainActivity.117
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence charSequence, int i4, int i5, int i6) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence charSequence, int i4, int i5, int i6) {
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable editable) {
                tzPickerAdapter.setQuery(editable.toString());
            }
        });
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.tzswitch.zone.MainActivity.118
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> adapterView, View view, int i4, long j) {
                String strIdAt = tzPickerAdapter.idAt(i4);
                if (strIdAt == null) {
                    return;
                }
                boolean zContains2 = MainActivity.this.zones.contains(strIdAt);
                MainActivity mainActivity = MainActivity.this;
                if (!zContains2) {
                    mainActivity.addZone(strIdAt);
                    dialog.dismiss();
                } else {
                    Toast.makeText(mainActivity, TzCatalog.name(strIdAt) + L10n.t(" 已在列表中"), 0).show();
                }
            }
        });
        dialog.setContentView(linearLayout);
        dialog.setCanceledOnTouchOutside(true);
        applyDialogWindow(dialog, DIALOG_W);
        dialog.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void addZone(String str) {
        if (this.zones.contains(str)) {
            showBanner(true, TzCatalog.name(str) + L10n.t(" 已在列表中"), this.C_WARN);
            return;
        }
        if (this.zones.size() >= 12) {
            showBanner(true, "已达上限 12 个地区", this.C_WARN);
            return;
        }
        boolean zIsEmpty = this.zones.isEmpty();
        this.zones.add(str);
        TzStore.save(this, this.zones);
        TzBackend.notifyCompanions(this);
        DragListBox dragListBox = this.listBox;
        if (dragListBox != null) {
            if (zIsEmpty) {
                dragListBox.removeAllViews();
            }
            View viewBuildCard = buildCard(str);
            this.listBox.addView(viewBuildCard, margin(0, 0, 0, dp(8)));
            this.cardViews.add(viewBuildCard);
            updateListTitle();
            refreshHighlight(false);
            refreshClocks();
            viewBuildCard.setAlpha(0.0f);
            viewBuildCard.setTranslationY(dp(18));
            viewBuildCard.setScaleX(0.95f);
            viewBuildCard.setScaleY(0.95f);
            viewBuildCard.animate().alpha(1.0f).translationY(0.0f).scaleX(1.0f).scaleY(1.0f).setDuration(250L).setInterpolator(SPRING).start();
        }
        showBanner(true, "已添加 " + TzCatalog.name(str) + " · " + str, this.C_ACCENT);
        haptic(this.rootView);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void confirmRemove(final String str) {
        if (this.zones.size() <= 1) {
            showBanner(true, "至少保留一个地区", this.C_WARN);
            return;
        }
        final Dialog dialog = new Dialog(this);
        dialog.getWindow().getDecorView().setLayoutDirection(0);
        dialog.requestWindowFeature(1);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        bg(linearLayout, this.C_CARD, this.C_STROKE, 1, 24);
        linearLayout.setPadding(dp(20), dp(18), dp(20), dp(14));
        linearLayout.addView(label("移除地区", 17, this.C_TEXT, true));
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        bg(linearLayout2, this.C_INSET, this.C_STROKE, 1, 14);
        linearLayout2.setPadding(dp(14), dp(12), dp(14), dp(12));
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(1);
        linearLayout3.addView(label(TzCatalog.name(str), 15, this.C_TEXT, true));
        linearLayout3.addView(labelRaw(str, 9, this.C_SUB, false), margin(0, dp(3), 0, 0));
        linearLayout2.addView(linearLayout3, new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout2.addView(labelRaw(TzCatalog.utcLabel(str), 10, this.C_ACCENT2, false));
        linearLayout.addView(linearLayout2, margin(0, dp(13), 0, 0));
        TextView textViewLabel = label("移除后不再显示在列表中，可随时重新添加；不影响系统当前时区。", 9, this.C_SUB, false);
        textViewLabel.setLineSpacing(dp(2), 1.0f);
        linearLayout.addView(textViewLabel, margin(0, dp(11), 0, dp(16)));
        LinearLayout linearLayout4 = new LinearLayout(this);
        linearLayout4.setOrientation(0);
        TextView textViewLabel2 = label("取消", 13, this.C_TEXT, true);
        textViewLabel2.setGravity(17);
        textViewLabel2.setPadding(0, dp(11), 0, dp(11));
        bg(textViewLabel2, 0, this.C_STROKE, 1, 14);
        attachPressBounce(textViewLabel2, 0.96f);
        textViewLabel2.setOnClickListener(new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.119
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams.rightMargin = dp(10);
        linearLayout4.addView(textViewLabel2, layoutParams);
        TextView textViewLabel3 = label("移除", 13, this.C_ERR, true);
        textViewLabel3.setGravity(17);
        textViewLabel3.setPadding(0, dp(11), 0, dp(11));
        bg(textViewLabel3, 452489585, this.C_ERR, 1, 14);
        attachPressBounce(textViewLabel3, 0.96f);
        textViewLabel3.setOnClickListener(new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.120
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
                MainActivity.this.removeZoneAnimated(str);
            }
        });
        linearLayout4.addView(textViewLabel3, new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout.addView(linearLayout4);
        dialog.setContentView(linearLayout);
        dialog.setCanceledOnTouchOutside(true);
        applyDialogWindow(dialog, DIALOG_W);
        dialog.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void removeZoneAnimated(String str) {
        int iIndexOf = this.zones.indexOf(str);
        if (iIndexOf < 0 || iIndexOf >= this.cardViews.size() || this.listBox == null) {
            this.zones.remove(str);
            TzStore.save(this, this.zones);
            rebuildList(false);
            return;
        }
        final View view = this.cardViews.get(iIndexOf);
        this.zones.remove(iIndexOf);
        this.cardViews.remove(iIndexOf);
        this.timeViews.remove(iIndexOf);
        this.badgeViews.remove(iIndexOf);
        this.relViews.remove(iIndexOf);
        this.dayViews.remove(iIndexOf);
        this.dstViews.remove(iIndexOf);
        TzStore.save(this, this.zones);
        TzBackend.notifyCompanions(this);
        updateListTitle();
        showBanner(true, "已移除 " + TzCatalog.name(str), this.C_ACCENT);
        haptic(this.rootView);
        final int height = view.getHeight();
        final LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) view.getLayoutParams();
        final int iDp = layoutParams != null ? layoutParams.bottomMargin : dp(8);
        if (height <= 0 || layoutParams == null) {
            this.listBox.removeView(view);
            if (this.zones.isEmpty()) {
                addEmptyHint();
                return;
            }
            return;
        }
        view.setClickable(false);
        ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(1.0f, 0.0f);
        valueAnimatorOfFloat.setDuration(210L);
        valueAnimatorOfFloat.setInterpolator(EASE);
        valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.tzswitch.zone.MainActivity.121
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                float fFloatValue = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                view.setAlpha(fFloatValue);
                view.setTranslationX((1.0f - fFloatValue) * MainActivity.this.dp(26));
                float f = (0.05f * fFloatValue) + 0.95f;
                view.setScaleX(f);
                view.setScaleY(f);
                layoutParams.height = Math.round(height * fFloatValue);
                layoutParams.bottomMargin = Math.round(iDp * fFloatValue);
                view.setLayoutParams(layoutParams);
            }
        });
        valueAnimatorOfFloat.addListener(new AnimatorListenerAdapter() { // from class: com.tzswitch.zone.MainActivity.122
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                if (MainActivity.this.listBox != null) {
                    MainActivity.this.listBox.removeView(view);
                    if (MainActivity.this.zones.isEmpty()) {
                        MainActivity.this.addEmptyHint();
                    }
                }
            }
        });
        valueAnimatorOfFloat.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showChangelogDialog() {
        String[][] strArr;
        int i;
        int i2;
        LinearLayout linearLayout;
        char c;
        final Dialog dialog = new Dialog(this);
        dialog.getWindow().getDecorView().setLayoutDirection(0);
        int i3 = 1;
        dialog.requestWindowFeature(1);
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        bg(linearLayout2, this.C_CARD, this.C_STROKE, 1, 24);
        linearLayout2.setPadding(dp(20), dp(18), dp(20), dp(14));
        int i4 = 10;
        linearLayout2.addView(dialogHeader("更新日志", "当前版本 v1.4.2", dialog), margin(0, 0, 0, dp(10)));
        int i5 = (int) (getResources().getDisplayMetrics().heightPixels * 0.52f);
        ScrollView scrollView = new ScrollView(this);
        scrollView.setVerticalScrollBarEnabled(false);
        scrollView.setOverScrollMode(2);
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(1);
        scrollView.addView(linearLayout3, new FrameLayout.LayoutParams(-1, -2));
        String[][] strArr2 = CHANGELOG;
        int length = strArr2.length;
        int i6 = 0;
        while (i6 < length) {
            String[] strArr3 = strArr2[i6];
            boolean zEquals = strArr3[0].equals(VERSION);
            String[][] strArr4 = strArr2;
            LinearLayout linearLayout4 = new LinearLayout(this);
            linearLayout4.setOrientation(i3);
            if (zEquals) {
                int i7 = this.C_ACCENT;
                i2 = i6;
                i = length;
                strArr = strArr4;
                bg(linearLayout4, (i7 & 16777215) | 436207616, (i7 & 16777215) | 1073741824, 1, 14);
                linearLayout4.setPadding(dp(13), dp(11), dp(13), dp(11));
            } else {
                strArr = strArr4;
                i = length;
                i2 = i6;
                linearLayout4.setPadding(dp(3), dp(i4), dp(3), dp(i4));
            }
            LinearLayout linearLayout5 = new LinearLayout(this);
            linearLayout5.setOrientation(0);
            linearLayout5.setGravity(16);
            linearLayout5.addView(labelRaw("v" + strArr3[0], 12, zEquals ? this.C_ACCENT : this.C_TEXT, true));
            if (zEquals) {
                TextView textViewLabel = label("当前版本", 8, this.C_ACCENT, false);
                textViewLabel.setPadding(dp(7), dp(2), dp(7), dp(2));
                int i8 = this.C_ACCENT;
                linearLayout = linearLayout4;
                bg(textViewLabel, (i8 & 16777215) | 436207616, (i8 & 16777215) | 1073741824, 1, 10);
                c = 65534;
                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
                layoutParams.leftMargin = dp(8);
                linearLayout5.addView(textViewLabel, layoutParams);
            } else {
                linearLayout = linearLayout4;
                c = 65534;
            }
            linearLayout.addView(linearLayout5);
            TextView textViewLabelRaw = labelRaw(L10n.exact(strArr3[1]), 11, zEquals ? this.C_TEXT : this.C_SUB, false);
            textViewLabelRaw.setLineSpacing(dp(3), 1.0f);
            linearLayout.addView(textViewLabelRaw, margin(0, dp(4), 0, 0));
            linearLayout3.addView(linearLayout, margin(0, 0, 0, dp(6)));
            i6 = i2 + 1;
            strArr2 = strArr;
            length = i;
            i3 = 1;
            i4 = 10;
        }
        linearLayout2.addView(scrollView, new LinearLayout.LayoutParams(-1, i5));
        TextView textViewLabel2 = label("知道了", 13, this.C_ACCENT, true);
        textViewLabel2.setGravity(17);
        textViewLabel2.setPadding(0, dp(11), 0, dp(11));
        int i9 = this.C_ACCENT;
        bg(textViewLabel2, (i9 & 16777215) | 436207616, i9, 1, 14);
        attachPressBounce(textViewLabel2, 0.96f);
        textViewLabel2.setOnClickListener(new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.123
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
        linearLayout2.addView(textViewLabel2, margin(0, dp(10), 0, 0));
        dialog.setContentView(linearLayout2);
        dialog.setCanceledOnTouchOutside(true);
        applyDialogWindow(dialog, DIALOG_W);
        dialog.show();
    }

    private View cardContent(View view) {
        if (view == null) {
            return null;
        }
        Object tag = view.getTag();
        if (tag instanceof View) {
            return (View) tag;
        }
        return null;
    }

    private View.OnTouchListener dragTouch(final View view) {
        return new View.OnTouchListener() { // from class: com.tzswitch.zone.MainActivity.124
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View view2, MotionEvent motionEvent) {
                int iIndexOf;
                int actionMasked = motionEvent.getActionMasked();
                if (actionMasked != 0) {
                    if (actionMasked != 1) {
                        if (actionMasked == 2) {
                            if (MainActivity.this.dragCard != null) {
                                MainActivity.this.dragLastRawY = motionEvent.getRawY();
                                MainActivity mainActivity = MainActivity.this;
                                int iDragScrollStep = mainActivity.dragScrollStep(mainActivity.dragLastRawY);
                                if (iDragScrollStep != 0 && MainActivity.this.scrollView != null && !MainActivity.this.dragScrollRunning) {
                                    MainActivity.this.dragScrollRunning = true;
                                    MainActivity.this.scrollView.postOnAnimation(MainActivity.this.dragScrollLoop);
                                } else if (iDragScrollStep == 0) {
                                    MainActivity.this.dragScrollRunning = false;
                                }
                                MainActivity mainActivity2 = MainActivity.this;
                                float fClampDragDy = mainActivity2.clampDragDy(mainActivity2.dragLastRawY - MainActivity.this.dragStartRaw);
                                MainActivity.this.dragCard.setTranslationY(fClampDragDy);
                                MainActivity.this.updateDragHover(fClampDragDy);
                            }
                            return true;
                        }
                        if (actionMasked != 3) {
                            return false;
                        }
                    }
                    MainActivity.this.dragScrollRunning = false;
                    if (MainActivity.this.scrollView != null) {
                        MainActivity.this.scrollView.requestDisallowInterceptTouchEvent(false);
                    }
                    MainActivity.this.finishDrag();
                    return true;
                }
                if (MainActivity.this.orderAnimating || (iIndexOf = MainActivity.this.cardViews.indexOf(view)) < 0) {
                    return false;
                }
                MainActivity.this.dragIndex = iIndexOf;
                MainActivity.this.dragHover = iIndexOf;
                MainActivity.this.dragCard = view;
                MainActivity.this.dragStartRaw = motionEvent.getRawY();
                MainActivity.this.dragLastRawY = motionEvent.getRawY();
                view.setElevation(0.0f);
                view.setAlpha(1.0f);
                if (MainActivity.this.listBox != null) {
                    MainActivity.this.listBox.setTopChild(view);
                }
                view.animate().cancel();
                view.setScaleX(1.0f);
                view.setScaleY(1.0f);
                view.animate().scaleX(1.015f).scaleY(1.05f).setDuration(130L).setInterpolator(MainActivity.EASE).start();
                MainActivity mainActivity3 = MainActivity.this;
                mainActivity3.bg(view, mainActivity3.blend(mainActivity3.C_CARD, MainActivity.this.C_ACCENT, 0.16f), MainActivity.this.C_ACCENT, 2, 16);
                MainActivity.this.haptic(view2, 3);
                if (MainActivity.this.scrollView != null) {
                    MainActivity.this.scrollView.requestDisallowInterceptTouchEvent(true);
                }
                return true;
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int dragScrollStep(float f) {
        float fMax;
        boolean z = false;
        if (this.scrollView == null) {
            return 0;
        }
        int i = getResources().getDisplayMetrics().heightPixels;
        int iDp = dp(96);
        int iDp2 = i - dp(170);
        float f2 = iDp;
        if (f < f2) {
            fMax = (f2 - f) / Math.max(1, iDp);
            z = true;
        } else {
            float f3 = iDp2;
            if (f <= f3) {
                return 0;
            }
            fMax = (f - f3) / Math.max(1, i - iDp2);
        }
        int iMax = Math.max(1, Math.round(dp(12) * Math.min(1.0f, fMax)));
        return z ? -iMax : iMax;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public float clampDragDy(float f) {
        if (this.dragCard == null || this.dragIndex < 0) {
            return f;
        }
        int iDp = dp(8);
        int height = 0;
        for (int i = 0; i < this.cardViews.size(); i++) {
            if (i != this.dragIndex) {
                height += this.cardViews.get(i).getHeight() + iDp;
            }
        }
        int top = this.dragCard.getTop();
        float height2 = this.dragCard.getHeight() * 0.025f;
        float fDp = dp(2);
        return Math.max(Math.min(0.0f, (-top) + height2 + fDp), Math.min(Math.max(0.0f, (((height - top) + iDp) - height2) - fDp), f));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateDragHover(float f) {
        int iComputeHover;
        if (this.dragCard == null || this.dragIndex < 0 || (iComputeHover = computeHover(f)) == this.dragHover) {
            return;
        }
        this.dragHover = iComputeHover;
        haptic(this.dragCard, 4);
        applyMakeWay();
    }

    private int computeHover(float f) {
        if (this.dragCard == null || this.dragIndex < 0) {
            return this.dragIndex;
        }
        int iDp = dp(8);
        ArrayList arrayList = new ArrayList();
        for (int i = 0; i < this.cardViews.size(); i++) {
            if (i != this.dragIndex) {
                arrayList.add(this.cardViews.get(i));
            }
        }
        float top = this.dragCard.getTop() + f;
        float f2 = Float.MAX_VALUE;
        int i2 = 0;
        int height = 0;
        for (int i3 = 0; i3 <= arrayList.size(); i3++) {
            if (i3 > 0) {
                height += ((View) arrayList.get(i3 - 1)).getHeight() + iDp;
            }
            float fAbs = Math.abs(top - height);
            if (fAbs < f2) {
                i2 = i3;
                f2 = fAbs;
            }
        }
        return i2;
    }

    private void applyMakeWay() {
        View view = this.dragCard;
        if (view == null || this.dragIndex < 0) {
            return;
        }
        int height = view.getHeight() + dp(8);
        int i = 0;
        while (i < this.cardViews.size()) {
            int i2 = this.dragIndex;
            if (i != i2) {
                int i3 = this.dragHover;
                int i4 = (i2 >= i3 || i <= i2 || i > i3) ? (i2 <= i3 || i < i3 || i >= i2) ? 0 : height : -height;
                View view2 = this.cardViews.get(i);
                Integer num = this.makeWayTargets.get(view2);
                if (num == null || num.intValue() != i4) {
                    this.makeWayTargets.put(view2, Integer.valueOf(i4));
                    view2.animate().translationY(i4).setDuration(DUR_BASE).setInterpolator(EASE).start();
                }
            }
            i++;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void finishDrag() {
        this.dragScrollRunning = false;
        View view = this.dragCard;
        final int i = this.dragIndex;
        final int i2 = this.dragHover;
        this.dragCard = null;
        this.dragIndex = -1;
        this.dragHover = -1;
        if (view == null || i < 0 || i >= this.cardViews.size()) {
            DragListBox dragListBox = this.listBox;
            if (dragListBox != null) {
                dragListBox.setTopChild(null);
                return;
            }
            return;
        }
        Iterator<View> it = this.cardViews.iterator();
        while (it.hasNext()) {
            it.next().animate().cancel();
        }
        this.makeWayTargets.clear();
        view.setAlpha(1.0f);
        view.setElevation(0.0f);
        view.setTranslationZ(0.0f);
        if (i2 < 0 || i2 == i) {
            Iterator<View> it2 = this.cardViews.iterator();
            while (it2.hasNext()) {
                it2.next().animate().translationY(0.0f).scaleX(1.0f).scaleY(1.0f).setDuration(190L).setInterpolator(EASE).start();
            }
            DragListBox dragListBox2 = this.listBox;
            if (dragListBox2 != null) {
                dragListBox2.setTopChild(null);
            }
            refreshHighlight(false);
            return;
        }
        int iDp = dp(8);
        int i3 = 0;
        int height = 0;
        for (int i4 = 0; i4 < this.cardViews.size(); i4++) {
            if (i4 != i) {
                if (i3 == i2) {
                    break;
                }
                height += this.cardViews.get(i4).getHeight() + iDp;
                i3++;
            }
        }
        int top = height - view.getTop();
        this.orderAnimating = true;
        view.animate().translationY(top).scaleX(1.0f).scaleY(1.0f).setDuration(210L).setInterpolator(EASE).withEndAction(new Runnable() { // from class: com.tzswitch.zone.MainActivity.125
            @Override // java.lang.Runnable
            public void run() {
                if (MainActivity.this.listBox != null) {
                    MainActivity.this.listBox.setTopChild(null);
                }
                MainActivity.this.commitOrder(i, i2);
                MainActivity.this.orderAnimating = false;
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void commitOrder(int i, int i2) {
        List<String> list;
        if (i < 0 || i >= this.zones.size() || i2 < 0 || i2 >= this.zones.size() || i == i2 || this.cardViews.size() != this.zones.size() || this.timeViews.size() != this.zones.size()) {
            rebuildList(false);
            return;
        }
        HashMap map = new HashMap();
        HashMap map2 = new HashMap();
        HashMap map3 = new HashMap();
        HashMap map4 = new HashMap();
        HashMap map5 = new HashMap();
        HashMap map6 = new HashMap();
        int i3 = 0;
        while (true) {
            int size = this.zones.size();
            list = this.zones;
            if (i3 >= size) {
                break;
            }
            String str = list.get(i3);
            map.put(str, this.cardViews.get(i3));
            map2.put(str, this.timeViews.get(i3));
            map3.put(str, this.badgeViews.get(i3));
            map4.put(str, this.relViews.get(i3));
            map5.put(str, this.dayViews.get(i3));
            map6.put(str, this.dstViews.get(i3));
            i3++;
        }
        this.zones.add(i2, list.remove(i));
        TzStore.save(this, this.zones);
        TzBackend.notifyCompanions(this);
        this.listBox.removeAllViews();
        this.cardViews.clear();
        this.timeViews.clear();
        this.badgeViews.clear();
        this.relViews.clear();
        this.dayViews.clear();
        this.dstViews.clear();
        for (String str2 : this.zones) {
            View view = (View) map.get(str2);
            if (view != null) {
                view.animate().cancel();
                view.setScaleX(1.0f);
                view.setScaleY(1.0f);
                view.setAlpha(1.0f);
                view.setTranslationY(0.0f);
                view.setTranslationZ(0.0f);
                View viewCardContent = cardContent(view);
                if (viewCardContent != null) {
                    viewCardContent.animate().cancel();
                    viewCardContent.setScaleX(1.0f);
                    viewCardContent.setScaleY(1.0f);
                }
                this.cardViews.add(view);
                this.timeViews.add((TextView) map2.get(str2));
                this.badgeViews.add((TextView) map3.get(str2));
                this.relViews.add((TextView) map4.get(str2));
                this.dayViews.add((TextView) map5.get(str2));
                this.dstViews.add((TextView) map6.get(str2));
                this.listBox.addView(view, margin(0, 0, 0, dp(8)));
            }
        }
        refreshHighlight(false);
        refreshClocks();
        haptic(this.rootView);
    }

    private void updateBackendStatusLabel() {
        TextView textView = this.backendStatusView;
        if (textView != null) {
            setTr(textView, backendStatusSummary());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void refreshStatus() {
        int iBackendMode = TzStore.backendMode(this);
        boolean z = false;
        if (iBackendMode == 2) {
            if (this.rootChecking) {
                setDot(this.C_WARN);
                setTr(this.tvStatus, "正在检测 Root 权限…");
                setTr(this.tvAction, "检测");
                setTr(this.tvHint, "正在请求 su 权限；首次使用请在 root 管理器弹窗中允许本应用。");
            } else {
                Boolean bool = this.rootReady;
                if (bool == null) {
                    setDot(this.C_WARN);
                    setTr(this.tvStatus, "Root 模式 · 待检测");
                    setTr(this.tvAction, "检测");
                    setTr(this.tvHint, "将执行 su -c id 检测 root 权限；授权后即可直接写入系统时区。");
                    checkRootAsync(false);
                } else if (bool.booleanValue()) {
                    setDot(this.C_ACCENT);
                    setTr(this.tvStatus, "Root 通道就绪 · su 权限");
                    setTr(this.tvAction, "刷新");
                    setTr(this.tvHint, "切换通过 su 执行 cmd alarm set-timezone，并用 setprop 兜底；需要在 root 管理器中允许本应用。");
                } else {
                    setDot(this.C_ERR);
                    setTr(this.tvStatus, "Root 未授权或 su 不可用");
                    setTr(this.tvAction, "检测");
                    setTr(this.tvHint, "请在 root 管理器中允许「时区快切」获得 su 权限，或到设置 →运行模式切换到 Shizuku。");
                }
            }
            updateBackendStatusLabel();
            return;
        }
        if (iBackendMode == 1) {
            boolean zShizukuRunning = TzBackend.shizukuRunning();
            if (zShizukuRunning && TzBackend.shizukuGranted()) {
                z = true;
            }
            if (!zShizukuRunning) {
                setDot(this.C_ERR);
                setTr(this.tvStatus, "Shizuku 服务未运行");
                setTr(this.tvAction, "说明");
                setTr(this.tvHint, "需要 Shizuku：请在 Shizuku 应用中通过无线调试启动服务后重新打开本页。本应用不会以任何方式修改未授权的系统设置。");
            } else if (!z) {
                setDot(this.C_WARN);
                setTr(this.tvStatus, "Shizuku 已运行 · uid " + TzBackend.shizukuUid() + " · 待授权");
                setTr(this.tvAction, "授权");
                setTr(this.tvHint, "首次使用需在 Shizuku 弹窗中允许「时区快切」执行特权操作，授权后即以 shell 身份写入系统时区。");
            } else {
                setDot(this.C_ACCENT);
                setTr(this.tvStatus, "Shizuku 通道就绪 · shell 权限");
                setTr(this.tvAction, "刷新");
                setTr(this.tvHint, "切换通过 cmd alarm set-timezone 以 shell 身份下发，与系统设置中手动改时区等价，属于系统级修改。");
            }
            updateBackendStatusLabel();
            return;
        }
        if (iBackendMode == 3) {
            if (TzBackend.shizukuRunning() && TzBackend.shizukuGranted()) {
                z = true;
            }
            boolean zEquals = Boolean.TRUE.equals(this.rootReady);
            if (z) {
                setDot(this.C_ACCENT);
                setTr(this.tvStatus, "自动回退 · Shizuku 就绪");
                setTr(this.tvAction, "刷新");
            } else if (zEquals) {
                setDot(this.C_ACCENT);
                setTr(this.tvStatus, "自动回退 · Root 就绪");
                setTr(this.tvAction, "刷新");
            } else {
                setDot(this.C_WARN);
                setTr(this.tvStatus, "自动回退 · 待检测到可用通道");
                setTr(this.tvAction, "检测");
            }
            setTr(this.tvHint, "自动回退模式会优先尝试 Shizuku，不可用时自动切到 Root 与系统 API。");
            updateBackendStatusLabel();
            return;
        }
        setDot(this.C_WARN);
        setTr(this.tvStatus, "未选择运行模式");
        setTr(this.tvAction, "选择");
        setTr(this.tvHint, "首次使用需要选择 Root 或 Shizuku；选择后可在设置 →运行模式里直接切换。");
        updateBackendStatusLabel();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onActionClick() {
        int iBackendMode = TzStore.backendMode(this);
        if (iBackendMode == 2) {
            checkRootAsync(true);
            return;
        }
        if (iBackendMode == 3) {
            checkRootAsync(false);
            refreshStatus();
            showBanner(true, "当前为自动回退通道（优先 Shizuku，其次 Root）", this.C_ACCENT);
        } else {
            if (iBackendMode == 0) {
                showBackendOnboarding();
                return;
            }
            if (!TzBackend.shizukuRunning()) {
                refreshStatus();
                showBanner(true, "Shizuku 服务未运行：请先在 Shizuku 应用中启动服务", this.C_WARN);
            } else {
                if (!TzBackend.shizukuGranted()) {
                    requestShizukuPermission();
                    return;
                }
                refreshStatus();
                showBanner(true, "Shizuku 通道正常 · uid " + TzBackend.shizukuUid(), this.C_ACCENT);
            }
        }
    }

    private void showLockedNotice() {
        showBanner(true, "自动检测中 · 已锁定手动切换", -1750963);
        haptic(this.rootView);
        this.ui.postDelayed(new Runnable() { // from class: com.tzswitch.zone.MainActivity.126
            @Override // java.lang.Runnable
            public void run() {
                MainActivity.this.shakeBanner();
            }
        }, 125L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void shakeBanner() {
        if (this.bannerBox == null) {
            return;
        }
        ObjectAnimator objectAnimator = this.bannerShake;
        if (objectAnimator != null) {
            objectAnimator.cancel();
            this.bannerShake = null;
        }
        this.bannerBox.setTranslationX(0.0f);
        float fDp = dp(9);
        float f = -fDp;
        ObjectAnimator objectAnimatorOfFloat = ObjectAnimator.ofFloat(this.bannerBox, "translationX", 0.0f, f, fDp, f * 0.75f, 0.75f * fDp, f * 0.45f, 0.45f * fDp, 0.0f);
        objectAnimatorOfFloat.setDuration(480L);
        objectAnimatorOfFloat.setInterpolator(new DecelerateInterpolator());
        objectAnimatorOfFloat.addListener(new AnimatorListenerAdapter() { // from class: com.tzswitch.zone.MainActivity.127
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                if (MainActivity.this.bannerShake == animator) {
                    MainActivity.this.bannerShake = null;
                    if (MainActivity.this.bannerBox != null) {
                        MainActivity.this.bannerBox.setTranslationX(0.0f);
                    }
                }
            }
        });
        this.bannerShake = objectAnimatorOfFloat;
        objectAnimatorOfFloat.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void toggleNext() {
        if (this.zones.isEmpty()) {
            return;
        }
        int iIndexOf = this.zones.indexOf(TzBackend.readSystemZone());
        List<String> list = this.zones;
        switchTo(list.get((iIndexOf + 1) % list.size()), false, "快捷方式");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void switchTo(final String str, boolean z, final String str2) {
        if (this.busy || str == null || str.length() == 0) {
            return;
        }
        if (TzStore.ipAuto(this) && !z) {
            showLockedNotice();
            return;
        }
        if (str.equals(TzBackend.readSystemZone())) {
            showBanner(true, TzCatalog.name(str) + " 已经是当前时区", this.C_ACCENT);
            return;
        }
        this.busy = true;
        TextView textView = this.tvAction;
        if (textView != null) {
            textView.setEnabled(false);
        }
        this.worker.execute(new Runnable() { // from class: com.tzswitch.zone.MainActivity.128
            @Override // java.lang.Runnable
            public void run() {
                final TzBackend.Result timeZone = TzBackend.setTimeZone(MainActivity.this, str, str2);
                String systemZone = TzBackend.readSystemZone();
                for (int i = 0; i < 10 && !str.equals(systemZone); i++) {
                    try {
                        Thread.sleep(100L);
                        systemZone = TzBackend.readSystemZone();
                    } catch (InterruptedException unused) {
                    }
                }
                final String fSystemZone = systemZone;
                MainActivity.this.ui.post(new Runnable() { // from class: com.tzswitch.zone.MainActivity.128.1
                    @Override // java.lang.Runnable
                    public void run() {
                        MainActivity.this.busy = false;
                        if (MainActivity.this.tvAction != null) {
                            MainActivity.this.tvAction.setEnabled(true);
                        }
                        boolean zEquals = str.equals(fSystemZone);
                        if (!zEquals) {
                            MainActivity.this.showBanner(true, "切换失败 · 点开看具体原因", MainActivity.this.C_ERR);
                            MainActivity.this.showSwitchFailDialog(str, timeZone, fSystemZone);
                        } else {
                            MainActivity.this.selfChangedZone = str;
                            MainActivity.this.selfChangedAt = System.currentTimeMillis();
                            MainActivity.this.showBanner(true, "已切换至 " + TzCatalog.name(str) + " · " + str + "（" + timeZone.methodName() + "）", MainActivity.this.C_ACCENT);
                            MainActivity.this.haptic(MainActivity.this.rootView);
                        }
                        MainActivity.this.refreshClocks();
                        MainActivity.this.refreshCurrentCard(true);
                        MainActivity.this.refreshHighlight(true);
                        MainActivity.this.refreshStatus();
                    }
                });
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void refreshClocks() {
        if (!L10n.lang().equals(this.dateFmtLang) || this.dateFmt == null) {
            this.dateFmt = new SimpleDateFormat(L10n.t("yyyy年M月d日 EEEE"), L10n.locale());
            this.dateFmtLang = L10n.lang();
        }
        String systemZone = TzBackend.readSystemZone();
        if (systemZone == null || systemZone.length() == 0) {
            systemZone = TimeZone.getDefault().getID();
        }
        TimeZone timeZoneTzFor = tzFor(systemZone);
        this.clockFmt.setTimeZone(timeZoneTzFor);
        this.dateFmt.setTimeZone(timeZoneTzFor);
        Date date = new Date();
        long time = date.getTime();
        TextView textView = this.tvClockBig;
        if (textView != null) {
            textView.setText(this.clockFmt.format(date));
            setTr(this.tvDate, this.dateFmt.format(date));
        }
        boolean z = false;
        for (int i = 0; i < this.timeViews.size() && i < this.zones.size(); i++) {
            String str = this.zones.get(i);
            this.timeViews.get(i).setText(fmtFor(str).format(date));
            if (i < this.relViews.size()) {
                TextView textView2 = this.relViews.get(i);
                String strRelativeOffsetLabel = TzCatalog.relativeOffsetLabel(str, systemZone, time);
                if (!strRelativeOffsetLabel.equals(textView2.getText().toString())) {
                    textView2.setText(strRelativeOffsetLabel);
                }
            }
            if (i < this.dayViews.size()) {
                TextView textView3 = this.dayViews.get(i);
                int iDayDiff = dayDiff(str, systemZone, time);
                if (iDayDiff == 0) {
                    if (textView3.getVisibility() != 8) {
                        textView3.setText("");
                        textView3.setVisibility(8);
                    }
                } else {
                    setTr(textView3, iDayDiff > 0 ? "＋1天" : "−1天");
                    if (textView3.getVisibility() != 0) {
                        textView3.setVisibility(0);
                    }
                }
            }
            if (i < this.dstViews.size()) {
                TextView textView4 = this.dstViews.get(i);
                if (tzFor(str).inDaylightTime(date)) {
                    if (textView4.getVisibility() != 0) {
                        textView4.setText("DST");
                        textView4.setVisibility(0);
                    }
                } else if (textView4.getVisibility() != 8) {
                    textView4.setText("");
                    textView4.setVisibility(8);
                }
            }
        }
        if (systemZone.equals(this.lastZone)) {
            return;
        }
        String str2 = this.lastZone;
        if (str2 != null && str2.length() > 0) {
            z = true;
        }
        this.lastZone = systemZone;
        refreshCurrentCard(z);
        refreshHighlight(z);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void refreshCurrentCard(boolean z) {
        String systemZone = TzBackend.readSystemZone();
        if (systemZone == null || systemZone.length() == 0) {
            systemZone = TimeZone.getDefault().getID();
        }
        TextView textView = this.tvCurrentZone;
        String string = textView == null ? "" : textView.getText().toString();
        boolean z2 = z && string.length() > 0 && !"--".equals(string) && !systemZone.equals(string);
        TextView textView2 = this.tvCurrentZone;
        if (textView2 != null) {
            textView2.setText(systemZone);
        }
        TextView textView3 = this.tvCurrentCity;
        if (textView3 != null) {
            setTr(textView3, TzCatalog.name(systemZone) + " · " + TzCatalog.utcLabel(systemZone));
        }
        if (z2) {
            animateHeroPulse(this.tvCurrentZone);
            animateHeroPulse(this.tvCurrentCity);
            animateHeroPulse(this.tvClockBig);
        }
        if (this.tvSameOffset != null) {
            String strDefaultCity = TzStore.defaultCity(this, TzCatalog.offsetMinutes(systemZone));
            if (strDefaultCity.length() > 0 && !strDefaultCity.equals(systemZone)) {
                this.tvSameOffset.setTag(strDefaultCity);
                setTr(this.tvSameOffset, "同 UTC首选 · " + TzCatalog.name(strDefaultCity) + "  ›");
                this.tvSameOffset.setVisibility(0);
            } else {
                this.tvSameOffset.setTag("");
                this.tvSameOffset.setVisibility(8);
            }
        }
        if (this.tvPrevZone != null) {
            String strLastPreviousZone = TzStore.lastPreviousZone(this);
            if (!TzStore.ipAuto(this) && strLastPreviousZone.length() > 0 && !strLastPreviousZone.equals(systemZone)) {
                this.tvPrevZone.setTag(strLastPreviousZone);
                setTr(this.tvPrevZone, "↺ 回到 " + TzCatalog.name(strLastPreviousZone));
                this.tvPrevZone.setVisibility(0);
            } else {
                this.tvPrevZone.setTag("");
                this.tvPrevZone.setVisibility(8);
            }
        }
        refreshRestorePill();
    }

    private void animateHeroPulse(View view) {
        if (view == null) {
            return;
        }
        view.animate().cancel();
        view.setAlpha(0.32f);
        view.setTranslationY(dp(8));
        view.animate().alpha(1.0f).translationY(0.0f).setDuration(220L).setInterpolator(EASE).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void refreshHighlight(boolean z) {
        String systemZone = TzBackend.readSystemZone();
        String str = this.activeCardZone;
        this.activeCardZone = systemZone;
        int i = 0;
        while (i < this.cardViews.size() && i < this.zones.size()) {
            final View view = this.cardViews.get(i);
            String str2 = this.zones.get(i);
            boolean zEquals = str2.equals(systemZone);
            boolean zEquals2 = str2.equals(str);
            TextView textView = i < this.badgeViews.size() ? this.badgeViews.get(i) : null;
            if (z && zEquals != zEquals2) {
                animateCardActiveState(view, zEquals);
                if (textView != null) {
                    setTr(textView, zEquals ? "● 当前" : "");
                    if (zEquals) {
                        textView.setAlpha(0.0f);
                        textView.setScaleX(0.85f);
                        textView.setScaleY(0.85f);
                        textView.animate().alpha(1.0f).scaleX(1.0f).scaleY(1.0f).setDuration(220L).setInterpolator(SPRING).start();
                    }
                }
                if (zEquals) {
                    view.animate().cancel();
                    view.animate().scaleX(1.018f).scaleY(1.018f).setDuration(110L).setInterpolator(EASE).withEndAction(new Runnable() { // from class: com.tzswitch.zone.MainActivity.129
                        @Override // java.lang.Runnable
                        public void run() {
                            view.animate().scaleX(1.0f).scaleY(1.0f).setDuration(190L).setInterpolator(MainActivity.SPRING).start();
                        }
                    }).start();
                }
            } else {
                ValueAnimator valueAnimatorRemove = this.cardColorAnims.remove(view);
                if (valueAnimatorRemove != null) {
                    valueAnimatorRemove.cancel();
                }
                view.setBackground(panel(zEquals ? this.C_CARD_ACTIVE : this.C_CARD, zEquals ? this.C_ACCENT : this.C_STROKE, zEquals ? 2 : 1, 16));
                roundOutline(view, 16);
                if (textView != null) {
                    setTr(textView, zEquals ? "● 当前" : "");
                    textView.setAlpha(1.0f);
                }
            }
            i++;
        }
    }

    private void animateCardActiveState(final View view, boolean z) {
        ValueAnimator valueAnimatorRemove = this.cardColorAnims.remove(view);
        if (valueAnimatorRemove != null) {
            valueAnimatorRemove.cancel();
        }
        final int i = z ? this.C_CARD : this.C_CARD_ACTIVE;
        final int i2 = z ? this.C_CARD_ACTIVE : this.C_CARD;
        final int i3 = z ? this.C_STROKE : this.C_ACCENT;
        final int i4 = z ? this.C_ACCENT : this.C_STROKE;
        final int iDp = dp(z ? 1 : 2);
        final int iDp2 = dp(z ? 2 : 1);
        final GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setCornerRadius(dp(16));
        view.setBackground(gradientDrawable);
        roundOutline(view, 16);
        final ArgbEvaluator argbEvaluator = new ArgbEvaluator();
        ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(0.0f, 1.0f);
        valueAnimatorOfFloat.setDuration(240L);
        valueAnimatorOfFloat.setInterpolator(EASE);
        valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.tzswitch.zone.MainActivity.130
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                float fFloatValue = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                gradientDrawable.setColor(((Integer) argbEvaluator.evaluate(fFloatValue, Integer.valueOf(i), Integer.valueOf(i2))).intValue());
                gradientDrawable.setStroke(Math.max(1, Math.round(iDp + ((iDp2 - iDp) * fFloatValue))), ((Integer) argbEvaluator.evaluate(fFloatValue, Integer.valueOf(i3), Integer.valueOf(i4))).intValue());
            }
        });
        valueAnimatorOfFloat.addListener(new AnimatorListenerAdapter() { // from class: com.tzswitch.zone.MainActivity.131
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                if (MainActivity.this.cardColorAnims.get(view) == animator) {
                    MainActivity.this.cardColorAnims.remove(view);
                }
            }
        });
        this.cardColorAnims.put(view, valueAnimatorOfFloat);
        valueAnimatorOfFloat.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int dayDiff(String str, String str2, long j) {
        int offset = tzFor(str2).getOffset(j);
        return (int) (floorDiv(j + tzFor(str).getOffset(j), 86400000L) - floorDiv(offset + j, 86400000L));
    }

    private long floorDiv(long j, long j2) {
        long j3 = j / j2;
        return ((j ^ j2) >= 0 || j2 * j3 == j) ? j3 : j3 - 1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public TimeZone tzFor(String str) {
        TimeZone timeZone = this.tzCache.get(str);
        if (timeZone != null) {
            return timeZone;
        }
        TimeZone timeZone2 = TimeZone.getTimeZone(str);
        this.tzCache.put(str, timeZone2);
        return timeZone2;
    }

    private SimpleDateFormat fmtFor(String str) {
        SimpleDateFormat simpleDateFormat = this.fmtCache.get(str);
        if (simpleDateFormat != null) {
            return simpleDateFormat;
        }
        SimpleDateFormat simpleDateFormat2 = new SimpleDateFormat("HH:mm:ss", Locale.US);
        simpleDateFormat2.setTimeZone(tzFor(str));
        this.fmtCache.put(str, simpleDateFormat2);
        return simpleDateFormat2;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showBanner(boolean z, String str, int i) {
        TextView textView;
        this.ui.removeCallbacks(this.bannerTick);
        if (this.bannerBox == null) {
            return;
        }
        if (!z || str == null || str.length() == 0) {
            hideBanner();
            return;
        }
        String strT = L10n.t(str);
        if (this.bannerBox.getVisibility() == 0 && this.bannerBox.getAlpha() > 0.95f && this.bannerColor == i && (textView = this.tvBanner) != null && strT.equals(textView.getText().toString())) {
            this.bannerCountdown = 3;
            TextView textView2 = this.tvBannerCount;
            if (textView2 != null) {
                textView2.setText("3");
            }
            this.ui.postDelayed(this.bannerTick, 1000L);
            return;
        }
        this.bannerBox.animate().cancel();
        ObjectAnimator objectAnimator = this.bannerShake;
        if (objectAnimator != null) {
            objectAnimator.cancel();
            this.bannerShake = null;
        }
        this.bannerBox.setTranslationX(0.0f);
        this.bannerSeq++;
        bg(this.bannerBox, (16777215 & i) | 436207616, i, 1, 14);
        this.tvBanner.setText(strT);
        this.tvBanner.setTextColor(i);
        TextView textView3 = this.bannerClose;
        if (textView3 != null) {
            textView3.setTextColor(i);
        }
        TextView textView4 = this.tvBannerCount;
        if (textView4 != null) {
            textView4.setText("3");
            this.tvBannerCount.setTextColor(i);
        }
        this.bannerColor = i;
        this.bannerCountdown = 3;
        layoutTitle(true, true);
        this.bannerBox.setVisibility(0);
        if (this.bannerBox.getAlpha() < 0.05f) {
            this.bannerBox.setTranslationY(dp(8));
        }
        this.bannerBox.animate().alpha(1.0f).translationY(0.0f).setDuration(DUR_BASE).setInterpolator(EASE).start();
        this.ui.postDelayed(this.bannerTick, 1000L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void hideBanner() {
        this.ui.removeCallbacks(this.bannerTick);
        if (this.bannerBox == null) {
            return;
        }
        ObjectAnimator objectAnimator = this.bannerShake;
        if (objectAnimator != null) {
            objectAnimator.cancel();
            this.bannerShake = null;
        }
        this.bannerBox.setTranslationX(0.0f);
        this.bannerBox.animate().cancel();
        final int i = this.bannerSeq + 1;
        this.bannerSeq = i;
        this.bannerBox.animate().alpha(0.0f).translationY(-dp(6)).setDuration(DUR_FAST).setInterpolator(EASE).withEndAction(new Runnable() { // from class: com.tzswitch.zone.MainActivity.132
            @Override // java.lang.Runnable
            public void run() {
                if (i != MainActivity.this.bannerSeq || MainActivity.this.bannerBox == null) {
                    return;
                }
                MainActivity.this.bannerBox.setVisibility(4);
                MainActivity.this.bannerBox.setAlpha(0.0f);
                MainActivity.this.bannerBox.setTranslationY(0.0f);
            }
        }).start();
        layoutTitle(false, true);
    }

    private LinearLayout dialogHeader(String str, String str2, Dialog dialog) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        linearLayout2.addView(label(str, 17, this.C_TEXT, true));
        linearLayout2.addView(label(str2, 9, this.C_SUB, false), margin(0, dp(3), 0, 0));
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout.addView(closeCircle(dialog), new LinearLayout.LayoutParams(fdp(30), fdp(30)));
        return linearLayout;
    }

    private TextView closeCircle(final Dialog dialog) {
        TextView textViewLabelRaw = labelRaw("×", 18, this.C_SUB, false);
        textViewLabelRaw.setGravity(17);
        bg(textViewLabelRaw, this.C_SOFT_FILL, this.C_STROKE, 1, 15);
        attachPressBounce(textViewLabelRaw, 0.88f);
        textViewLabelRaw.setOnClickListener(new View.OnClickListener() { // from class: com.tzswitch.zone.MainActivity.133
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
        return textViewLabelRaw;
    }

    private void applyDialogWindow(Dialog dialog, float f) {
        Window window = dialog.getWindow();
        if (window == null) {
            return;
        }
        window.setBackgroundDrawable(new ColorDrawable(0));
        WindowManager.LayoutParams attributes = window.getAttributes();
        attributes.width = (int) (getResources().getDisplayMetrics().widthPixels * f);
        attributes.height = -2;
        attributes.dimAmount = 0.62f;
        window.setAttributes(attributes);
        window.addFlags(2);
        window.setWindowAnimations(R.style.TzDialogAnim);
    }

    private void attachPressBounce(View view, final float f) {
        if (view == null) {
            return;
        }
        view.setOnTouchListener(new View.OnTouchListener() { // from class: com.tzswitch.zone.MainActivity.134
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View view2, MotionEvent motionEvent) {
                int actionMasked = motionEvent.getActionMasked();
                if (actionMasked == 0) {
                    view2.animate().cancel();
                    view2.animate().scaleX(f).scaleY(f).setDuration(95L).setInterpolator(MainActivity.EASE).start();
                    return false;
                }
                if (actionMasked != 1 && actionMasked != 3) {
                    return false;
                }
                view2.animate().cancel();
                view2.animate().scaleX(1.0f).scaleY(1.0f).setDuration(MainActivity.DUR_BASE).setInterpolator(MainActivity.SPRING).start();
                return false;
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void haptic(View view) {
        haptic(view, 1);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void haptic(View view, int i) {
        if (view == null || !TzStore.haptic(this)) {
            return;
        }
        view.performHapticFeedback(i);
    }

    private void setDot(int i) {
        View view = this.statusDot;
        if (view != null) {
            view.setBackground(dotDrawable(i));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void bg(View view, int i, int i2, int i3, int i4) {
        if (view == null) {
            return;
        }
        view.setBackground(panel(i, i2, i3, i4));
        roundOutline(view, i4);
    }

    private void roundOutline(View view, final int i) {
        if (view == null) {
            return;
        }
        view.setOutlineProvider(new ViewOutlineProvider() { // from class: com.tzswitch.zone.MainActivity.135
            @Override // android.view.ViewOutlineProvider
            public void getOutline(View view2, Outline outline) {
                outline.setRoundRect(0, 0, view2.getWidth(), view2.getHeight(), Math.max(MainActivity.this.dp(1), MainActivity.this.dp(i)));
            }
        });
        view.setClipToOutline(true);
    }

    private GradientDrawable panel(int i, int i2, int i3, int i4) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(i);
        gradientDrawable.setCornerRadius(dp(i4));
        if (i3 > 0 && i2 != 0) {
            gradientDrawable.setStroke(Math.max(dp(i3), 1), i2);
        }
        return gradientDrawable;
    }

    private GradientDrawable dotDrawable(int i) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setShape(1);
        gradientDrawable.setColor(i);
        return gradientDrawable;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public TextView labelRaw(String str, int i, int i2, boolean z) {
        TextView textView = new TextView(this);
        textView.setText(str);
        textView.setTextSize(i);
        textView.setTextColor(i2);
        textView.setIncludeFontPadding(false);
        if (z) {
            textView.setTypeface(Typeface.create("sans-serif-medium", 0));
        }
        return textView;
    }

    private TextView label(String str, int i, int i2, boolean z) {
        TextView textView = new TextView(this);
        setTr(textView, str);
        textView.setTextSize(i);
        textView.setTextColor(i2);
        textView.setIncludeFontPadding(false);
        if (z) {
            textView.setTypeface(Typeface.create("sans-serif-medium", 0));
        }
        return textView;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setTr(TextView textView, String str) {
        if (textView != null) {
            textView.setText(L10n.t(str));
        }
    }

    private TextView caption(String str) {
        TextView textViewLabel = label(str, 9, this.C_SUB, false);
        textViewLabel.setLetterSpacing(0.08f);
        return textViewLabel;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public LinearLayout.LayoutParams margin(int i, int i2, int i3, int i4) {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.leftMargin = i;
        layoutParams.topMargin = i2;
        layoutParams.rightMargin = i3;
        layoutParams.bottomMargin = i4;
        return layoutParams;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int blend(int i, int i2, float f) {
        float fMax = Math.max(0.0f, Math.min(1.0f, f));
        int i3 = (i >>> 24) & 255;
        int i4 = (i >>> 16) & 255;
        int i5 = (i >>> 8) & 255;
        int i6 = i & 255;
        return ((int) (i6 + (((i2 & 255) - i6) * fMax))) | (((int) (i3 + ((((i2 >>> 24) & 255) - i3) * fMax))) << 24) | (((int) (i4 + ((((i2 >>> 16) & 255) - i4) * fMax))) << 16) | (((int) (i5 + ((((i2 >>> 8) & 255) - i5) * fMax))) << 8);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int dp(int i) {
        return Math.round(i * getResources().getDisplayMetrics().density * this.uiScale);
    }

    private int resolveLauncherAccentIndex() {
        boolean z = this.dark;
        int i = z ? TzStore.accentDark(this) : TzStore.accentLight(this);
        int iCustom = z ? TzStore.customDark(this) : TzStore.customLight(this);
        int[] iArr = {-16411031, -14326805, -16215630, -8635667, -1419252, -2414729, -2024120, -2525434};
        if (iCustom != 0) {
            int iBest = 0;
            long jMax = Long.MAX_VALUE;
            int iR = (iCustom >> 16) & 255;
            int iG = (iCustom >> 8) & 255;
            int iB = iCustom & 255;
            for (int k = 0; k < iArr.length; k++) {
                int iCr = (iArr[k] >> 16) & 255;
                int iCg = (iArr[k] >> 8) & 255;
                int iCb = iArr[k] & 255;
                long j = ((long) (iR - iCr)) * ((long) (iR - iCr)) + ((long) (iG - iCg)) * ((long) (iG - iCg)) + ((long) (iB - iCb)) * ((long) (iB - iCb));
                if (j < jMax) {
                    jMax = j;
                    iBest = k;
                }
            }
            return iBest;
        }
        if (i < 0 || i >= iArr.length) {
            i = z ? 0 : 1;
        }
        return i;
    }

    private void syncLauncherIcon(boolean z) {
        try {
            int i = resolveLauncherAccentIndex();
            if (!z && TzStore.launcherIcon(this) == i) {
                return;
            }
            PackageManager packageManager = getPackageManager();
            for (int k = 0; k < 8; k++) {
                ComponentName componentName = new ComponentName(this, getPackageName() + ".LauncherAccent" + k);
                packageManager.setComponentEnabledSetting(componentName, k == i ? 1 : 2, 1);
            }
            TzStore.setLauncherIcon(this, i);
        } catch (Throwable unused) {
        }
    }

    private float computeUiScale() {
        try {
            DisplayMetrics displayMetrics = getResources().getDisplayMetrics();
            float fDensity = displayMetrics.density <= 0.0f ? 1.0f : displayMetrics.density;
            float fWidthDp = displayMetrics.widthPixels / fDensity;
            float fHeightDp = displayMetrics.heightPixels / fDensity;
            float fShortDp = Math.min(fWidthDp, fHeightDp);
            float f = fShortDp / 400.0f;
            if (f < 0.88f) {
                f = 0.88f;
            }
            if (f > 1.22f) {
                f = 1.22f;
            }
            if (Math.abs(f - 1.0f) < 0.04f) {
                f = 1.0f;
            }
            return f;
        } catch (Throwable unused) {
            return 1.0f;
        }
    }

    private float fs() {
        return Math.max(0.85f, Math.min(2.0f, getResources().getConfiguration().fontScale));
    }

    private int fdp(int i) {
        return Math.round(dp(i) * fs());
    }

    private class DragListBox extends LinearLayout {
        private View topChild;

        DragListBox(Context context) {
            super(context);
            setChildrenDrawingOrderEnabled(true);
            setClipChildren(false);
            setClipToPadding(false);
        }

        void setTopChild(View view) {
            if (this.topChild == view) {
                return;
            }
            this.topChild = view;
            invalidate();
        }

        @Override // android.view.ViewGroup
        protected int getChildDrawingOrder(int i, int i2) {
            int iIndexOfChild;
            View view = this.topChild;
            return (view != null && (iIndexOfChild = indexOfChild(view)) >= 0) ? i2 == i + (-1) ? iIndexOfChild : i2 >= iIndexOfChild ? i2 + 1 : i2 : i2;
        }
    }

    private class DragHandleView extends View {
        private final Paint paint;

        DragHandleView(Context context) {
            super(context);
            Paint paint = new Paint(1);
            this.paint = paint;
            paint.setColor(MainActivity.this.C_SUB);
            paint.setAlpha(165);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeWidth(MainActivity.this.dp(2));
        }

        @Override // android.view.View
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float width = getWidth() / 2.0f;
            float height = getHeight() / 2.0f;
            float fDp = MainActivity.this.dp(7);
            float fDp2 = MainActivity.this.dp(5);
            for (int i = -1; i <= 1; i++) {
                float f = height + (i * fDp2);
                canvas.drawLine(width - fDp, f, width + fDp, f, this.paint);
            }
        }
    }

    private class TzPickerAdapter extends BaseAdapter {
        private final List<String> all;
        private final String current;
        private final List<String> shown;

        @Override // android.widget.Adapter
        public long getItemId(int i) {
            return i;
        }

        TzPickerAdapter(List<String> list) {
            ArrayList arrayList = new ArrayList();
            this.shown = arrayList;
            this.all = list;
            this.current = TzBackend.readSystemZone();
            arrayList.addAll(list);
        }

        void setQuery(String str) {
            this.shown.clear();
            String lowerCase = str == null ? "" : str.trim().toLowerCase(Locale.US);
            if (lowerCase.length() == 0) {
                this.shown.addAll(this.all);
            } else {
                for (String str2 : this.all) {
                    if (str2.toLowerCase(Locale.US).contains(lowerCase) || TzCatalog.name(str2).toLowerCase(Locale.US).contains(lowerCase) || TzCatalog.zhName(str2).toLowerCase(Locale.US).contains(lowerCase) || TzCatalog.utcLabel(str2).toLowerCase(Locale.US).contains(lowerCase)) {
                        this.shown.add(str2);
                    }
                }
            }
            notifyDataSetChanged();
        }

        String idAt(int i) {
            if (i < 0 || i >= this.shown.size()) {
                return null;
            }
            return this.shown.get(i);
        }

        @Override // android.widget.Adapter
        public int getCount() {
            return this.shown.size();
        }

        @Override // android.widget.Adapter
        public Object getItem(int i) {
            return idAt(i);
        }

        @Override // android.widget.Adapter
        public View getView(int i, View view, ViewGroup viewGroup) {
            Holder holder;
            View view2;
            String str = this.shown.get(i);
            if (view == null) {
                LinearLayout linearLayout = new LinearLayout(MainActivity.this);
                linearLayout.setOrientation(0);
                linearLayout.setGravity(16);
                linearLayout.setPadding(MainActivity.this.dp(6), MainActivity.this.dp(9), MainActivity.this.dp(6), MainActivity.this.dp(9));
                linearLayout.setHapticFeedbackEnabled(false);
                LinearLayout linearLayout2 = new LinearLayout(MainActivity.this);
                linearLayout2.setOrientation(1);
                MainActivity mainActivity = MainActivity.this;
                TextView textViewLabelRaw = mainActivity.labelRaw("", 14, mainActivity.C_TEXT, true);
                MainActivity mainActivity2 = MainActivity.this;
                TextView textViewLabelRaw2 = mainActivity2.labelRaw("", 9, mainActivity2.C_SUB, false);
                linearLayout2.addView(textViewLabelRaw);
                MainActivity mainActivity3 = MainActivity.this;
                linearLayout2.addView(textViewLabelRaw2, mainActivity3.margin(0, mainActivity3.dp(2), 0, 0));
                linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(0, -2, 1.0f));
                MainActivity mainActivity4 = MainActivity.this;
                TextView textViewLabelRaw3 = mainActivity4.labelRaw("", 10, mainActivity4.C_ACCENT2, false);
                linearLayout.addView(textViewLabelRaw3);
                holder = new Holder();
                holder.city = textViewLabelRaw;
                holder.zone = textViewLabelRaw2;
                holder.utc = textViewLabelRaw3;
                linearLayout.setTag(holder);
                view2 = linearLayout;
            } else {
                holder = (Holder) view.getTag();
                view2 = view;
            }
            boolean zContains = MainActivity.this.zones.contains(str);
            boolean zEquals = str.equals(this.current);
            holder.city.setText(TzCatalog.name(str));
            TextView textView = holder.city;
            MainActivity mainActivity5 = MainActivity.this;
            textView.setTextColor(zEquals ? mainActivity5.C_ACCENT : zContains ? mainActivity5.C_SUB : mainActivity5.C_TEXT);
            holder.zone.setText(str);
            MainActivity.this.setTr(holder.utc, zEquals ? "当前" : zContains ? "已添加" : TzCatalog.utcLabel(str));
            TextView textView2 = holder.utc;
            MainActivity mainActivity6 = MainActivity.this;
            textView2.setTextColor(zEquals ? mainActivity6.C_ACCENT : zContains ? mainActivity6.C_STROKE : mainActivity6.C_ACCENT2);
            return view2;
        }
    }

    private static class Holder {
        TextView city;
        TextView utc;
        TextView zone;

        private Holder() {
        }
    }

    private class SoftFadeView extends View {
        private final boolean fromTop;
        private final Paint fadePaint;
        private LinearGradient fadeShader;

        SoftFadeView(Context context, boolean z) {
            super(context);
            this.fromTop = z;
            this.fadePaint = new Paint(1);
            setClickable(false);
            setFocusable(false);
        }

        private void rebuildShader() {
            float height = getHeight();
            if (height <= 0.0f) {
                this.fadeShader = null;
                return;
            }
            int color = this.fromTop ? MainActivity.this.C_BG_TOP : MainActivity.this.C_BG_BOTTOM;
            int opaque = (color & 16777215) | (-16777216);
            int mid = this.fromTop ? ((color & 16777215) | (216 << 24)) : ((color & 16777215) | (64 << 24));
            int clear = color & 16777215;
            int[] colors = this.fromTop ? new int[]{opaque, mid, clear} : new int[]{clear, mid, opaque};
            float[] positions = this.fromTop ? new float[]{0.0f, 0.45f, 1.0f} : new float[]{0.0f, 0.55f, 1.0f};
            this.fadeShader = new LinearGradient(0.0f, 0.0f, 0.0f, height, colors, positions, Shader.TileMode.CLAMP);
        }

        void refresh() {
            rebuildShader();
            invalidate();
        }

        @Override // android.view.View
        protected void onSizeChanged(int i, int i2, int i3, int i4) {
            super.onSizeChanged(i, i2, i3, i4);
            rebuildShader();
        }

        @Override // android.view.View
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            if (this.fadeShader == null) {
                rebuildShader();
            }
            if (this.fadeShader != null) {
                this.fadePaint.setShader(this.fadeShader);
                canvas.drawRect(0.0f, 0.0f, getWidth(), getHeight(), this.fadePaint);
            }
        }
    }

    private class TzLogoView extends View {
        private final Paint logoPaint = new Paint(1);
        private final RectF logoRect = new RectF();

        TzLogoView(Context context) {
            super(context);
            setClickable(false);
            setFocusable(false);
        }

        @Override // android.view.View
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth();
            float h = getHeight();
            if (w <= 0.0f || h <= 0.0f) {
                return;
            }
            float fRadius = Math.min(w, h) * 0.235f;
            this.logoPaint.setStyle(Paint.Style.FILL);
            this.logoPaint.setShader(new LinearGradient(0.0f, 0.0f, w, h, MainActivity.this.C_ACCENT, MainActivity.this.blend(MainActivity.this.C_ACCENT, -1, 0.55f), Shader.TileMode.CLAMP));
            this.logoRect.set(0.0f, 0.0f, w, h);
            canvas.drawRoundRect(this.logoRect, fRadius, fRadius, this.logoPaint);
            this.logoPaint.setShader(null);
            this.logoPaint.setStyle(Paint.Style.STROKE);
            this.logoPaint.setStrokeCap(Paint.Cap.ROUND);
            this.logoPaint.setColor(-327683);
            this.logoPaint.setStrokeWidth(w * 0.052f);
            float cx = w / 2.0f;
            float cy = h / 2.0f;
            canvas.drawCircle(cx, cy, Math.min(w, h) * 0.228f, this.logoPaint);
            this.logoPaint.setStrokeWidth(w * 0.045f);
            canvas.drawLine(cx, cy, cx - (w * 0.113f), cy - (h * 0.065f), this.logoPaint);
            canvas.drawLine(cx, cy, cx + (w * 0.143f), cy - (h * 0.0825f), this.logoPaint);
            this.logoPaint.setStrokeWidth(w * 0.030f);
            canvas.drawLine(cx, cy - (h * 0.206f), cx, cy - (h * 0.132f), this.logoPaint);
            canvas.drawLine(cx + (w * 0.206f), cy, cx + (w * 0.132f), cy, this.logoPaint);
            canvas.drawLine(cx, cy + (h * 0.206f), cx, cy + (h * 0.132f), this.logoPaint);
            canvas.drawLine(cx - (w * 0.206f), cy, cx - (w * 0.132f), cy, this.logoPaint);
        }
    }

    private class LiquidNavIndicator extends View {
        private final float bleed;
        private final float maxExpand;
        private float lift;
        private final Paint fillPaint;
        private final RectF rect;

        LiquidNavIndicator(Context context, int iBleed, int iMaxExpand) {
            super(context);
            this.bleed = iBleed;
            this.maxExpand = iMaxExpand;
            this.lift = 0.0f;
            this.fillPaint = new Paint(1);
            this.rect = new RectF();
        }

        float getLift() {
            return this.lift;
        }

        void setLift(float f) {
            this.lift = f;
            invalidate();
        }

        @Override // android.view.View
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float width = getWidth();
            float height = getHeight();
            if (width <= this.bleed * 2.0f || height <= this.bleed * 2.0f) {
                return;
            }
            float fExpand = this.maxExpand * this.lift;
            float fInset = Math.max(0.0f, this.bleed - fExpand);
            this.rect.set(fInset, fInset, width - fInset, height - fInset);
            MainActivity mainActivity = MainActivity.this;
            this.fillPaint.setColor((mainActivity.blend(mainActivity.C_CARD, MainActivity.this.C_ACCENT, 0.34f) & 16777215) | Integer.MIN_VALUE);
            float fRadius = this.rect.height() / 2.0f;
            canvas.drawRoundRect(this.rect, fRadius, fRadius, this.fillPaint);
        }
    }

    private class TimeScrubberView extends View {
        private TimeScrubberListener listener;
        private int minutes;
        private final Paint paint;
        private ValueAnimator scaleAnim;
        private float thumbScale;
        private final RectF trackRect;

        TimeScrubberView(Context context) {
            super(context);
            this.paint = new Paint(1);
            this.trackRect = new RectF();
            this.minutes = 720;
            this.thumbScale = 1.0f;
        }

        void setOnChangeListener(TimeScrubberListener timeScrubberListener) {
            this.listener = timeScrubberListener;
        }

        void setMinutes(int i) {
            this.minutes = Math.max(0, Math.min(1439, i));
            invalidate();
        }

        private void animateThumb(float f) {
            ValueAnimator valueAnimator = this.scaleAnim;
            if (valueAnimator != null) {
                valueAnimator.cancel();
            }
            ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(this.thumbScale, f);
            this.scaleAnim = valueAnimatorOfFloat;
            valueAnimatorOfFloat.setDuration(150L);
            this.scaleAnim.setInterpolator(MainActivity.SPRING);
            this.scaleAnim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.tzswitch.zone.MainActivity.TimeScrubberView.1
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator valueAnimator2) {
                    TimeScrubberView.this.thumbScale = ((Float) valueAnimator2.getAnimatedValue()).floatValue();
                    TimeScrubberView.this.invalidate();
                }
            });
            this.scaleAnim.start();
        }

        @Override // android.view.View
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float width = getWidth();
            float height = getHeight();
            if (width <= 0.0f || height <= 0.0f) {
                return;
            }
            float fDp = MainActivity.this.dp(14);
            float fMax = Math.max(1.0f, width - (fDp * 2.0f));
            float f = height / 2.0f;
            float fDp2 = MainActivity.this.dp(6);
            float f2 = ((this.minutes / 1439.0f) * fMax) + fDp;
            this.paint.setStyle(Paint.Style.FILL);
            this.paint.setColor(MainActivity.this.C_INSET);
            float f3 = fDp2 / 2.0f;
            float f4 = f - f3;
            float f5 = f + f3;
            this.trackRect.set(fDp, f4, width - fDp, f5);
            canvas.drawRoundRect(this.trackRect, f3, f3, this.paint);
            this.paint.setColor(MainActivity.this.C_SOFT_STROKE);
            for (int i = 6; i <= 18; i += 6) {
                canvas.drawCircle(((i / 24.0f) * fMax) + fDp, f, MainActivity.this.dp(2), this.paint);
            }
            this.paint.setColor((MainActivity.this.C_ACCENT & 16777215) | (-1728053248));
            this.trackRect.set(fDp, f4, f2, f5);
            canvas.drawRoundRect(this.trackRect, f3, f3, this.paint);
            float fDp3 = MainActivity.this.dp(10) * this.thumbScale;
            this.paint.setColor((MainActivity.this.C_ACCENT & 16777215) | 855638016);
            canvas.drawCircle(f2, f, MainActivity.this.dp(4) + fDp3, this.paint);
            this.paint.setColor(MainActivity.this.C_ACCENT);
            canvas.drawCircle(f2, f, fDp3, this.paint);
            this.paint.setColor(MainActivity.this.dark ? -16249576 : -1);
            canvas.drawCircle(f2, f, fDp3 * 0.42f, this.paint);
        }

        @Override // android.view.View
        public boolean onTouchEvent(MotionEvent motionEvent) {
            float fDp = MainActivity.this.dp(14);
            float fMax = Math.max(1.0f, getWidth() - (2.0f * fDp));
            int actionMasked = motionEvent.getActionMasked();
            if (actionMasked == 0) {
                ViewParent parent = getParent();
                if (parent != null) {
                    parent.requestDisallowInterceptTouchEvent(true);
                }
                animateThumb(1.26f);
            } else {
                if (actionMasked == 1 || actionMasked == 3) {
                    animateThumb(1.0f);
                    return true;
                }
                if (actionMasked != 2) {
                    return super.onTouchEvent(motionEvent);
                }
            }
            int iRound = Math.round((Math.max(0.0f, Math.min(1.0f, (motionEvent.getX() - fDp) / fMax)) * 1425.0f) / 15.0f) * 15;
            if (iRound != this.minutes) {
                this.minutes = iRound;
                invalidate();
                TimeScrubberListener timeScrubberListener = this.listener;
                if (timeScrubberListener != null) {
                    timeScrubberListener.onMinutesChanged(this.minutes, true);
                }
            }
            return true;
        }
    }

    private class ToggleSwitch extends View {
        private float anim;
        private ValueAnimator animator;
        private boolean checked;
        private OnCheckedChange listener;
        private final Paint paint;
        private float pressAnim;
        private ValueAnimator pressAnimator;
        private final RectF thumbRect;

        ToggleSwitch(Context context) {
            super(context);
            this.paint = new Paint(1);
            this.thumbRect = new RectF();
            setClickable(true);
        }

        void setOnCheckedChange(OnCheckedChange onCheckedChange) {
            this.listener = onCheckedChange;
        }

        void setChecked(boolean z, boolean z2) {
            this.checked = z;
            float f = z ? 1.0f : 0.0f;
            ValueAnimator valueAnimator = this.animator;
            if (valueAnimator != null) {
                valueAnimator.cancel();
                this.animator = null;
            }
            if (!z2) {
                this.anim = f;
                invalidate();
                return;
            }
            ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(this.anim, f);
            this.animator = valueAnimatorOfFloat;
            valueAnimatorOfFloat.setDuration(220L);
            this.animator.setInterpolator(MainActivity.EASE);
            this.animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.tzswitch.zone.MainActivity.ToggleSwitch.1
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator valueAnimator2) {
                    ToggleSwitch.this.anim = ((Float) valueAnimator2.getAnimatedValue()).floatValue();
                    ToggleSwitch.this.invalidate();
                }
            });
            this.animator.start();
        }

        private void animatePress(float f) {
            ValueAnimator valueAnimator = this.pressAnimator;
            if (valueAnimator != null) {
                valueAnimator.cancel();
            }
            ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(this.pressAnim, f);
            this.pressAnimator = valueAnimatorOfFloat;
            valueAnimatorOfFloat.setDuration(120L);
            this.pressAnimator.setInterpolator(MainActivity.EASE);
            this.pressAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.tzswitch.zone.MainActivity.ToggleSwitch.2
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator valueAnimator2) {
                    ToggleSwitch.this.pressAnim = ((Float) valueAnimator2.getAnimatedValue()).floatValue();
                    ToggleSwitch.this.invalidate();
                }
            });
            this.pressAnimator.start();
        }

        void toggle() {
            setChecked(!this.checked, true);
            MainActivity.this.haptic(this);
            OnCheckedChange onCheckedChange = this.listener;
            if (onCheckedChange != null) {
                onCheckedChange.onCheckedChanged(this.checked);
            }
        }

        @Override // android.view.View
        public boolean onTouchEvent(MotionEvent motionEvent) {
            int actionMasked = motionEvent.getActionMasked();
            if (actionMasked == 0) {
                animatePress(1.0f);
                return true;
            }
            if (actionMasked != 1) {
                if (actionMasked == 3) {
                    animatePress(0.0f);
                    return true;
                }
                return super.onTouchEvent(motionEvent);
            }
            animatePress(0.0f);
            if (motionEvent.getX() >= 0.0f && motionEvent.getX() <= getWidth() && motionEvent.getY() >= 0.0f && motionEvent.getY() <= getHeight()) {
                toggle();
                performClick();
            }
            return true;
        }

        @Override // android.view.View
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float width = getWidth();
            float height = getHeight();
            float f = height / 2.0f;
            this.paint.setStyle(Paint.Style.FILL);
            Paint paint = this.paint;
            MainActivity mainActivity = MainActivity.this;
            paint.setColor(mainActivity.blend(mainActivity.C_STROKE, MainActivity.this.C_ACCENT, this.anim));
            canvas.drawRoundRect(0.0f, 0.0f, width, height, f, f, this.paint);
            float fDp = MainActivity.this.dp(3);
            float f2 = f - fDp;
            float fDp2 = (f2 * 2.0f) + (MainActivity.this.dp(4) * this.pressAnim);
            float f3 = (((width - (2.0f * fDp)) - fDp2) * this.anim) + fDp;
            this.thumbRect.set(f3, fDp, fDp2 + f3, height - fDp);
            this.paint.setColor(MainActivity.this.dark ? -1 : -460036);
            canvas.drawRoundRect(this.thumbRect, f2, f2, this.paint);
        }
    }
}
