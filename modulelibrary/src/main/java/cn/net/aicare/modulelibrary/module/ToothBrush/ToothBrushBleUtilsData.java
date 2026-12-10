package cn.net.aicare.modulelibrary.module.ToothBrush;


import com.pingwang.bluetoothlib.config.CmdConfig;
import com.pingwang.bluetoothlib.device.BaseBleDeviceData;
import com.pingwang.bluetoothlib.device.BleDevice;
import com.pingwang.bluetoothlib.device.BleSendCmdUtil;
import com.pingwang.bluetoothlib.device.SendBleBean;
import com.pingwang.bluetoothlib.device.SendMcuBean;
import com.pingwang.bluetoothlib.device.wifibleDevice.WifiBleDeviceData;
import com.pingwang.bluetoothlib.listener.OnBleOtherDataListener;
import com.pingwang.bluetoothlib.listener.OnBleVersionListener;
import com.pingwang.bluetoothlib.listener.OnMcuParameterListener;
import com.pingwang.bluetoothlib.utils.BleLog;
import com.pingwang.bluetoothlib.utils.BleStrUtils;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/**
 * BLE牙刷解析演示类
 * CID 可配置，当前支持 0x0012、0x0095（兼容旧值 0x002D）
 * 支持通过 {@link WifiBleDeviceData} 进行 WiFi 配网
 */
public class ToothBrushBleUtilsData extends BaseBleDeviceData implements OnBleOtherDataListener {

    /**
     * 旧版纯 BLE 牙刷 CID
     */
    public final static int TOOTHBRUSH_BLE = 0x002D;
    /**
     * WiFi+BLE 牙刷 CID 0x0012
     */
    public final static int TOOTHBRUSH_CID_0012 = 0x0012;
    /**
     * WiFi+BLE 牙刷 CID 0x0095
     */
    public final static int TOOTHBRUSH_CID_0095 = 0x0095;

    private BleDevice mBleDevice = null;
    private int mCid = TOOTHBRUSH_BLE;
    private volatile static ToothBrushBleUtilsData toothBrushBleUtilsData = null;
    private WifiBleDeviceData mWifiBleDeviceData;
    private WifiBleDeviceData.OnWiFiBleCallback mOnWiFiBleCallback;


    private ToothBrushBleUtilsData(BleDevice bleDevice, OnBleToothBrushCallback onBleToothBrushCallback, int cid,
                                  WifiBleDeviceData.OnWiFiBleCallback onWiFiBleCallback) {
        super(bleDevice);
        mBleDevice = bleDevice;
        mCid = resolveCid(cid, bleDevice);
        appSyncTime();
        this.mOnBleToothBrushCallback = onBleToothBrushCallback;
        this.mOnWiFiBleCallback = onWiFiBleCallback;
        mWifiBleDeviceData = WifiBleDeviceData.getInstance(bleDevice);
        mWifiBleDeviceData.addOnWiFiBleCallback(onWiFiBleCallback);
        bleDevice.setOnBleOtherDataListener(this);
        mBleDevice.setOnBleVersionListener(new OnBleVersionListener() {
            @Override
            public void onBmVersion(String version) {
                //蓝牙版本号
//                if (mOnBleToothBrushCallback != null) {
//                    mOnBleToothBrushCallback.onVersion(version);
//                }
            }

            @Override
            public void onBmVersion46(String version) {
                if (mOnBleToothBrushCallback != null) {
                    mOnBleToothBrushCallback.onVersion(version);
                }
            }
        });
        bleDevice.setOnMcuParameterListener(new OnMcuParameterListener() {
            @Override
            public void onMcuBatteryStatus(int status, int battery) {
                if (mOnBleToothBrushCallback != null) {
                    mOnBleToothBrushCallback.onGetBattery(status, battery);
                }
            }
        });


    }

    public static ToothBrushBleUtilsData getInstance() {
        return toothBrushBleUtilsData;
    }


    /**
     * 初始化，CID 优先取设备自身 CID（支持 0x0012 / 0x0095 / 0x002D）
     * bleDevice 为空时保留当前实例。设备对象未变化时只更新回调，避免重复注册监听和重复同步时间。
     *
     * @param bleDevice   蓝牙操作类
     * @param bleCallback 蓝牙基础回调接口
     */
    public static void init(BleDevice bleDevice, OnBleToothBrushCallback bleCallback) {
        init(bleDevice, bleCallback, -1, null);
    }

    /**
     * 初始化（含 WiFi 配网回调）
     *
     * @param bleDevice         蓝牙操作类
     * @param bleCallback       蓝牙基础回调接口
     * @param onWiFiBleCallback wifi 配网回调
     */
    public static void init(BleDevice bleDevice, OnBleToothBrushCallback bleCallback,
                            WifiBleDeviceData.OnWiFiBleCallback onWiFiBleCallback) {
        init(bleDevice, bleCallback, -1, onWiFiBleCallback);
    }

    /**
     * 初始化并指定 CID
     *
     * @param bleDevice   蓝牙操作类
     * @param bleCallback 蓝牙基础回调接口
     * @param cid         设备 CID，传 -1 时使用设备自身 CID；支持 {@link #TOOTHBRUSH_CID_0012}、{@link #TOOTHBRUSH_CID_0095}、{@link #TOOTHBRUSH_BLE}
     */
    public static void init(BleDevice bleDevice, OnBleToothBrushCallback bleCallback, int cid) {
        init(bleDevice, bleCallback, cid, null);
    }

    /**
     * 初始化并指定 CID（含 WiFi 配网回调）
     *
     * @param bleDevice         蓝牙操作类
     * @param bleCallback       蓝牙基础回调接口
     * @param cid               设备 CID，传 -1 时使用设备自身 CID
     * @param onWiFiBleCallback wifi 配网回调 {@link WifiBleDeviceData.OnWiFiBleCallback}
     */
    public static void init(BleDevice bleDevice, OnBleToothBrushCallback bleCallback, int cid,
                            WifiBleDeviceData.OnWiFiBleCallback onWiFiBleCallback) {
        if (bleDevice == null) {
            BleLog.e("ToothBrushBleUtilsData init: bleDevice is null");
            return;
        }
        synchronized (ToothBrushBleUtilsData.class) {
            ToothBrushBleUtilsData current = toothBrushBleUtilsData;
            int resolvedCid = resolveCid(cid, bleDevice);
            if (current != null && current.mBleDevice == bleDevice) {
                current.mOnBleToothBrushCallback = bleCallback;
                current.mCid = resolvedCid;
                current.updateWiFiBleCallback(onWiFiBleCallback);
                return;
            }
            ToothBrushBleUtilsData created = new ToothBrushBleUtilsData(bleDevice, bleCallback, resolvedCid, onWiFiBleCallback);
            if (current != null) {
                current.release();
            }
            toothBrushBleUtilsData = created;
        }
    }

    /**
     * 是否支持的牙刷 CID
     */
    public static boolean isSupportCid(int cid) {
        return cid == TOOTHBRUSH_CID_0012 || cid == TOOTHBRUSH_CID_0095 || cid == TOOTHBRUSH_BLE;
    }

    private static int resolveCid(int cid, BleDevice bleDevice) {
        if (isSupportCid(cid)) {
            return cid;
        }
        if (bleDevice != null) {
            int deviceCid = bleDevice.getCid();
            if (isSupportCid(deviceCid)) {
                return deviceCid;
            }
        }
        return TOOTHBRUSH_BLE;
    }

    /**
     * 修改当前 CID（收发 A7 均使用该值）
     *
     * @param cid {@link #TOOTHBRUSH_CID_0012}、{@link #TOOTHBRUSH_CID_0095} 或 {@link #TOOTHBRUSH_BLE}
     */
    public void setCid(int cid) {
        if (!isSupportCid(cid)) {
            BleLog.e("ToothBrushBleUtilsData setCid unsupported: 0x" + Integer.toHexString(cid));
            return;
        }
        mCid = cid;
    }

    /**
     * 当前使用的 CID
     */
    public int getCid() {
        return mCid;
    }

    /**
     * 更新 WiFi 配网回调（同一设备复用实例时）
     */
    private void updateWiFiBleCallback(WifiBleDeviceData.OnWiFiBleCallback onWiFiBleCallback) {
        if (mWifiBleDeviceData == null) {
            mOnWiFiBleCallback = onWiFiBleCallback;
            return;
        }
        if (mOnWiFiBleCallback != null) {
            mWifiBleDeviceData.removeOnWiFiBleCallback(mOnWiFiBleCallback);
        }
        mOnWiFiBleCallback = onWiFiBleCallback;
        mWifiBleDeviceData.addOnWiFiBleCallback(onWiFiBleCallback);
    }

    /**
     * 卸掉当前设备上的监听，避免更换设备后旧对象继续收到数据
     */
    private void release() {
        mOnBleToothBrushCallback = null;
        if (mWifiBleDeviceData != null) {
            if (mOnWiFiBleCallback != null) {
                mWifiBleDeviceData.removeOnWiFiBleCallback(mOnWiFiBleCallback);
            }
            mWifiBleDeviceData.clear();
            mWifiBleDeviceData = null;
        }
        mOnWiFiBleCallback = null;
        if (mBleDevice == null) {
            return;
        }
        mBleDevice.setOnBleOtherDataListener(null);
        mBleDevice.setOnBleVersionListener(null);
        mBleDevice.setOnMcuParameterListener(null);
        mBleDevice.setOnBleDeviceDataListener(null);
        mBleDevice.setOnBleHandshakeListener(null);
        mBleDevice.setOnDisConnectedListener(null);
    }


    /**
     * 获取到蓝牙设备对象
     *
     * @return 蓝牙设备
     */
    public BleDevice getBleDevice() {
        return mBleDevice;
    }

    @Override
    public void onNotifyOtherData(String uuid, byte[] data) {
        try {
            byte one = data[0];
            if (one == CmdConfig.SEND_MCU_START) {
                byte sum = 0;
                for (int i = 1; i < data.length - 2; i++) {
                    sum += data[i];
                }
                if (sum == data[data.length - 2]) {
                    //校验和满足
                    int startIndex = 4;
                    //有包头,2cid,长度
                    int two = data[3] & 0xFF;
                    if (data.length >= (two + startIndex)) {
                        int type = ((data[1] & 0xFF) << 8) + (data[2] & 0xFF);
                        byte[] returnData = new byte[two];
                        System.arraycopy(data, startIndex, returnData, 0, two);
                        onNotifyData(uuid, returnData, type);
                    }
                }
            }
        } catch (Exception e) {
            BleLog.e("指令解析异常:" + e.toString() + "  " + BleStrUtils.byte2HexStr(data));
        }
    }

    /**
     * A7返回的数据
     *
     * @param uuid  uuid
     * @param bytes 字节
     * @param type  类型
     */
    @Override
    public void onNotifyData(String uuid, byte[] bytes, int type) {
        try {
            if (mOnBleToothBrushCallback != null) {
                mOnBleToothBrushCallback.onShowData("蓝牙返回的A7(cid=0x" + Integer.toHexString(type) + "): " + BleStrUtils.byte2HexStr(bytes));
            }
            if (type != mCid) return;
            switch (bytes[0]) {
                case ToothBrushBleCmd.GET_TOOTHBRUSH_TIME_GEARS:
                    if (bytes.length >= 5) {
                        int brushingTime = ((bytes[1] & 0xFF) << 8) | (bytes[2] & 0xFF);
                        int gears = bytes[3] & 0xFF;
                        int gearsFrom = bytes[4] & 0xFF;
                        if (mOnBleToothBrushCallback != null) {
                            mOnBleToothBrushCallback.onGetDefaultGearAndDuration(brushingTime, gears, gearsFrom);
                        }
                    }
                    break;
                case ToothBrushBleCmd.SET_TOOTHBRUSH_TIME_GEARS:
                case ToothBrushBleCmd.SET_MANUAL_MODE:
                    if (bytes.length >= 2) {
                        if (mOnBleToothBrushCallback != null) {
                            mOnBleToothBrushCallback.onSetDefaultModeAndManualModeResult(bytes[0]&0xFF, bytes[1] & 0xFF);
                        }

                    }
                    break;
                case ToothBrushBleCmd.GET_MANUAL_MODE:
                    if (bytes.length >= 7) {
                        int hz = ((bytes[2] & 0xFF) << 8)|(bytes[3] & 0xFF);
                        int duty = bytes[4] & 0xFF;//占空比
                        int time = ((bytes[5] & 0xFF) << 8)|(bytes[6] & 0xFF);
                        if (mOnBleToothBrushCallback != null) {
                            mOnBleToothBrushCallback.onGetManualParameter(time, hz, duty);
                        }
                    }
                    break;
                case (byte) ToothBrushBleCmd.REPORT_CURRENT_GEARS: {
                    int mode = bytes[1] & 0xFF;
                    int gear = bytes[2] & 0xFF;
                    int step = bytes[3] & 0xFF;
                    if (mOnBleToothBrushCallback != null) {
                        mOnBleToothBrushCallback.onMcuSendCurGear(mode, gear, step);
                    }
                }
                break;
                case (byte) ToothBrushBleCmd.BRUSH_TEETH_TO_COMPLETE:
                    if (bytes.length >= 9) {
                        int mode = bytes[1] & 0xFF;
                        int timeH = (bytes[2] & 0xFF) << 8;
                        int timeL = bytes[3] & 0xFF;
                        int lTimeH = (bytes[4] & 0xFF) << 8;
                        int lTimeL = bytes[5] & 0xFF;
                        int rTimeH = (bytes[6] & 0xFF) << 8;
                        int rTimeL = bytes[7] & 0xFF;
                        int battery = bytes[8] & 0xFF;
                        if (mOnBleToothBrushCallback != null) {
                            mOnBleToothBrushCallback.onTestFinish(timeH + timeL, lTimeH + lTimeL, rTimeH + rTimeL, mode, battery);
                        }
                    }

                    break;
                case ToothBrushBleCmd.THE_TRIAL_ORDER:
                    //试用指令
                    if (bytes.length >= 2) {
                        if (mOnBleToothBrushCallback != null) {
                            mOnBleToothBrushCallback.onTryOutResult(bytes[1] & 0xFF);
                        }
                    }
                    break;
                case ToothBrushBleCmd.GET_SECOND_GEARS:
                    if (bytes.length >= 2) {
                        if (mOnBleToothBrushCallback != null) {
                            mOnBleToothBrushCallback.onTwoLevelModeDefault(bytes[1] & 0xFF);
                        }
                    }
                    break;

                case (byte) ToothBrushBleCmd.REPORT_CURRENT_GEARS_BLE:
                    //实时工作数据 0xFC
                    //mode: 0x00 关闭电机；0x01-0xfe 模式编码；0xFF 手动档位
                    if (bytes.length >= 8) {
                        int mode = bytes[1] & 0xFF;
                        int gear = bytes[2] & 0xFF;
                        int area = bytes[3] & 0xFF;
                        int workTime = ((bytes[4] & 0xFF) << 8) | (bytes[5] & 0xFF);
                        int defaultTime = ((bytes[6] & 0xFF) << 8) | (bytes[7] & 0xFF);
                        // step：目前在刷的区域；旧固件无该字节时回退为 area
                        int step = bytes.length >= 9 ? (bytes[8] & 0xFF) : area;
                        if (mOnBleToothBrushCallback != null) {
                            mOnBleToothBrushCallback.onBleSendCurGear(mode, gear, area, workTime, defaultTime, step);
                        }
                    }
                    break;

                case (byte) ToothBrushBleCmd.DEVICE_LANGUAGE:
                    //播报语音（语言） 0x0E
                    if (bytes.length >= 2) {
                        if (mOnBleToothBrushCallback != null) {
                            mOnBleToothBrushCallback.onDeviceLanguageResult(bytes[1] & 0xFF);
                        }
                    }
                    break;
                case (byte) ToothBrushBleCmd.TRAVEL_LOCK:
                    //旅行锁 开关 0x0F
                    if (bytes.length >= 2) {
                        if (mOnBleToothBrushCallback != null) {
                            mOnBleToothBrushCallback.onTravelLockResult(bytes[1] == 0x00);
                        }
                    }
                    break;
                case (byte) ToothBrushBleCmd.GET_MODE_GEAR_INFO:
                    //APP查询指定模式档位信息 0x10
                    if (bytes.length >= 2) {
                        int model = bytes[1] & 0xFF;
                        int gearNum = bytes[2] & 0xFF;
                        if (mOnBleToothBrushCallback != null) {
                            mOnBleToothBrushCallback.onModeGearInfo(model, gearNum);
                        }
                    }
                    break;
                case (byte) ToothBrushBleCmd.ANTI_SPLASH_MODE:
                    //防飞溅模式 开关 0x11
                    if (bytes.length >= 2) {
                        if (mOnBleToothBrushCallback != null) {
                            mOnBleToothBrushCallback.onAntiSplashModeResult(bytes[1] == 0x00);
                        }
                    }
                    break;
                case (byte) ToothBrushBleCmd.UPDATE_FOUR_RESULT_DATA:
                    //四区数据上报 0x12，分区时长字节位对齐六区
                    if (bytes.length >= 19) {
                        int fourMode = bytes[1] & 0xFF;
                        int fourWorkTime = ((bytes[2] & 0xFF) << 8) | (bytes[3] & 0xFF);
                        int topRightTime = ((bytes[4] & 0xFF) << 8) | (bytes[5] & 0xFF);
                        int bottomRightTime = ((bytes[6] & 0xFF) << 8) | (bytes[7] & 0xFF);
                        int topLeftTime = ((bytes[8] & 0xFF) << 8) | (bytes[9] & 0xFF);
                        int bottomLeftTime = ((bytes[10] & 0xFF) << 8) | (bytes[11] & 0xFF);
                        int fourBattery = bytes[12] & 0xFF;
                        int fourDefaultTime = ((bytes[13] & 0xFF) << 8) | (bytes[14] & 0xFF);
                        if (mOnBleToothBrushCallback != null) {
                            mOnBleToothBrushCallback.onFourResultData(fourMode, fourWorkTime,
                                    topRightTime, bottomRightTime, topLeftTime, bottomLeftTime,
                                    fourBattery, fourDefaultTime);
                        }
                    }
                    break;

                case (byte) ToothBrushBleCmd.UPDATE_SIX_RESULT_DATA:
                    //六区数据上报 0xFA
                    if (bytes.length >= 19) {
                        int sixMode = bytes[1] & 0xFF;
                        int sixWorkTime = ((bytes[2] & 0xFF) << 8) | (bytes[3] & 0xFF);
                        int topMiddleTime = ((bytes[4] & 0xFF) << 8) | (bytes[5] & 0xFF);
                        int bottomMiddleTime = ((bytes[6] & 0xFF) << 8) | (bytes[7] & 0xFF);
                        int sixTopRightTime = ((bytes[8] & 0xFF) << 8) | (bytes[9] & 0xFF);
                        int sixBottomRightTime = ((bytes[10] & 0xFF) << 8) | (bytes[11] & 0xFF);
                        int sixTopLeftTime = ((bytes[12] & 0xFF) << 8) | (bytes[13] & 0xFF);
                        int sixBottomLeftTime = ((bytes[14] & 0xFF) << 8) | (bytes[15] & 0xFF);
                        int sixBattery = bytes[16] & 0xFF;
                        int sixDefaultTime = ((bytes[17] & 0xFF) << 8) | (bytes[18] & 0xFF);
                        if (mOnBleToothBrushCallback != null) {
                            mOnBleToothBrushCallback.onSixResultData(sixMode, sixWorkTime,
                                    topMiddleTime, bottomMiddleTime,
                                    sixTopRightTime, sixBottomRightTime,
                                    sixTopLeftTime, sixBottomLeftTime,
                                    sixBattery, sixDefaultTime);
                        }
                    }
                    break;

                case (byte) ToothBrushBleCmd.UPDATE_SIXTEEN_RESULT_DATA:
                    //十六面数据上报 0xFB
                    if (bytes.length >= 39) {
                        int sixteenMode = bytes[1] & 0xFF;
                        int sixteenWorkTime = ((bytes[2] & 0xFF) << 8) | (bytes[3] & 0xFF);
                        int topMiddleOuter = ((bytes[4] & 0xFF) << 8) | (bytes[5] & 0xFF);
                        int bottomMiddleOuter = ((bytes[6] & 0xFF) << 8) | (bytes[7] & 0xFF);
                        int topLeftOuter = ((bytes[8] & 0xFF) << 8) | (bytes[9] & 0xFF);
                        int bottomLeftOuter = ((bytes[10] & 0xFF) << 8) | (bytes[11] & 0xFF);
                        int topRightOuter = ((bytes[12] & 0xFF) << 8) | (bytes[13] & 0xFF);
                        int bottomRightOuter = ((bytes[14] & 0xFF) << 8) | (bytes[15] & 0xFF);
                        int topLeftOcclusal = ((bytes[16] & 0xFF) << 8) | (bytes[17] & 0xFF);
                        int topMiddleInner = ((bytes[18] & 0xFF) << 8) | (bytes[19] & 0xFF);
                        int topRightOcclusal = ((bytes[20] & 0xFF) << 8) | (bytes[21] & 0xFF);
                        int bottomLeftOcclusal = ((bytes[22] & 0xFF) << 8) | (bytes[23] & 0xFF);
                        int bottomMiddleInner = ((bytes[24] & 0xFF) << 8) | (bytes[25] & 0xFF);
                        int bottomRightOcclusal = ((bytes[26] & 0xFF) << 8) | (bytes[27] & 0xFF);
                        int topLeftInner = ((bytes[28] & 0xFF) << 8) | (bytes[29] & 0xFF);
                        int bottomLeftInner = ((bytes[30] & 0xFF) << 8) | (bytes[31] & 0xFF);
                        int topRightInner = ((bytes[32] & 0xFF) << 8) | (bytes[33] & 0xFF);
                        int bottomRightInner = ((bytes[34] & 0xFF) << 8) | (bytes[35] & 0xFF);
                        int sixteenBattery = bytes[36] & 0xFF;
                        int sixteenDefaultTime = ((bytes[37] & 0xFF) << 8) | (bytes[38] & 0xFF);
                        if (mOnBleToothBrushCallback != null) {
                            mOnBleToothBrushCallback.onSixteenResultData(sixteenMode, sixteenWorkTime,
                                    topMiddleOuter, bottomMiddleOuter,
                                    topLeftOuter, bottomLeftOuter,
                                    topRightOuter, bottomRightOuter,
                                    topLeftOcclusal, topMiddleInner, topRightOcclusal,
                                    bottomLeftOcclusal, bottomMiddleInner, bottomRightOcclusal,
                                    topLeftInner, bottomLeftInner,
                                    topRightInner, bottomRightInner,
                                    sixteenBattery, sixteenDefaultTime);
                        }
                    }
                    break;

                case (byte) ToothBrushBleCmd.GET_SUPPORTED_FEATURES:
                    //获取支持的功能 0x80
                    if (bytes.length >= 3 && mOnBleToothBrushCallback != null) {
                        int area = bytes[1] & 0xFF;
                        int funByte = bytes[2] & 0xFF;
                        boolean deviceSwitch = (funByte & 0x01) == 1;
                        boolean gearSwitch = ((funByte >> 1) & 0x01) == 1;
                        boolean tryOutSwitch = ((funByte >> 2) & 0x01) == 1;
                        boolean customGear = ((funByte >> 3) & 0x01) == 1;
                        boolean travelLock = ((funByte >> 4) & 0x01) == 1;
                        boolean antiSplash = ((funByte >> 5) & 0x01) == 1;
                        mOnBleToothBrushCallback.onSupportedFunList(area, deviceSwitch, gearSwitch, tryOutSwitch, customGear, travelLock, antiSplash);
                    }
                    break;

                default:
                    break;

            }
        } catch (Exception e) {
            BleLog.e("指令解析异常:" + e.toString() + "  " + BleStrUtils.byte2HexStr(bytes));
        }
    }


    /**
     * A6返回的数据
     *
     * @param uuid uuid
     * @param hex  十六进制
     */
    @Override
    public void onNotifyDataA6(String uuid, byte[] hex) {
        try {
            if (mOnBleToothBrushCallback != null) {
                mOnBleToothBrushCallback.onShowData("蓝牙返回的A6: " + BleStrUtils.byte2HexStr(hex));
            }
            switch (hex[0]) {
                case (byte) ToothBrushBleCmd.GET_TOOTHBRUSH_GEARS:
                    disposeSupportGears(hex);
                    break;
                case ToothBrushBleCmd.REQUEST_TOKEN:
                    int result = hex[1] & 0xFF;
                    if (mOnBleToothBrushCallback != null) {
                        mOnBleToothBrushCallback.onGetTokenResult(result);
                    }
                    break;
                //牙刷请求专用指令
                case (byte) ToothBrushBleCmd.REQUEST_CODE:
                    if (hex[1] == ToothBrushBleCmd.REQUEST_OFFLINE_HISTORY_NUM) {
                        // MCU回复历史记录条数
                        mcuCallbackOfflineHistoryNum(hex);
                    } else if (hex[1] == ToothBrushBleCmd.MCU_SEND_OFFLINE_HISTORY) {
                        // MCU发送离线历史记录
                        //历史记录每次只会返回一条,需要APP主动请求下一条
                        mcuSendOfflineHistory(hex);
                    } else if (hex[1] == ToothBrushBleCmd.MCU_SEND_OFFLINE_HISTORY_STATE) {
                        int state = hex[2] & 0xFF;
                        if (state == 0x00 || state == 0x01) {
                            appRequestClearOfflineHistory();
                        }
                    }
                    break;

                default:

                    break;

            }
        } catch (Exception e) {
            BleLog.e("指令解析异常:" + e.toString() + "  " + BleStrUtils.byte2HexStr(hex));
            e.printStackTrace();
        }
    }


    /**
     * 牙刷支持的档位
     *
     * @param hex 十六进制
     */
    private void disposeSupportGears(byte[] hex) {
        if (hex.length > 4 && hex[1] == 0x01) {
            int stair = hex[2] & 0xFF;
            int secondLevel = hex[3] & 0xFF;
            List<Integer> stairs = new ArrayList<>();
            List<Integer> secondLevels = new ArrayList<>();
            if (hex.length >= 4 + stair) {
                for (int i = 0; i < stair; i++) {
                    stairs.add((int) hex[i + 4] & 0xFF);
                }
            }
            if (hex.length >= 4 + stair + secondLevel) {
                for (int i = 0; i < secondLevel; i++) {
                    secondLevels.add((int) hex[i + 4 + stair] & 0xFF);
                }

            }
            if (mOnBleToothBrushCallback != null) {
                mOnBleToothBrushCallback.onGetSupportGears(stairs, secondLevels);
            }
        }


    }

    private OnBleToothBrushCallback mOnBleToothBrushCallback;


    public interface OnBleToothBrushCallback {

        /**
         * 版本号
         * version number
         *
         * @param Version 版本号
         */
        default void onVersion(String Version) {
        }

        /**
         * 牙刷支持的档位
         * Gear supported by toothbrush
         *
         * @param staif       一级档位 First gear
         * @param secondLevel 二级档位 Second gear
         */
        default void onGetSupportGears(List<Integer> staif, List<Integer> secondLevel) {
        }

        /**
         * 获取电量
         * Get battery
         *
         * @param batteryStatus   电池充电状态  Battery charging status
         *                        0x00：没有充电（默认） 0x00: No charging (default)
         *                        0x01：充电中  0x01: Charging
         *                        0x02：充满电 0x02: Fully charged
         *                        0x03：充电异常 0x03: abnormal charging
         * @param batteryQuantity 电池电量百分比 （0—100） Battery power percentage (0-100)
         */
        default void onGetBattery(int batteryStatus, int batteryQuantity) {
        }

        /**
         * 获得到默认的刷牙档位和时长
         * Get the default brushing position and duration
         *
         * @param time     刷牙时长 Brushing time
         * @param gear     刷牙档位  Brushing gear
         * @param gearFrom 刷牙档位级别  Brushing gear level
         */
        default void onGetDefaultGearAndDuration(int time, int gear, int gearFrom) {
        }

        /**
         * 请求授权的回调
         * Callback to request authorization
         *
         * @param result 0：没有 1：已经授权 2：不需要授权 3：授权成功 {@link ToothBrushBleCmd#NO_TOKEN}
         */
        default void onGetTokenResult(int result) {
        }

        /**
         * 获取手动档位的参数
         * Get the parameters of manual gear
         *
         * @param time 时长  duration
         * @param hz   频率  frequency
         * @param duty 占空比 Duty cycle
         */
        default void onGetManualParameter(int time, int hz, int duty) {
        }


        /**
         * MCU 上报当前工作档位和工作阶段
         *
         * @param mode 0x00：关闭电机
         *             0x01-0xfe：牙刷的模式编码（洁白模式、敏感模式等等）
         *             0xFF：手动设置档位
         * @param gear 属于档位级别：
         *             0x00：不支持级别
         *             0x01：一级档位
         *             0x02：二级档位
         * @param step 工作阶段 1-4，不支持填 0xFF（阶段切换时，牙刷需停止工作
         *             1s，以提示用户切换刷牙方向）
         */
        default void onMcuSendCurGear(int mode, int gear, int step) {
        }

        /**
         * 设置默认档位和手动模式结果回调
         *
         * @param type   类型 {@link ToothBrushBleCmd#SET_TOOTHBRUSH_TIME_GEARS} And {@link ToothBrushBleCmd#SET_MANUAL_MODE}
         * @param result 0：设置成功 1：设置失败 2：不支持设置
         */
        default void onSetDefaultModeAndManualModeResult(int type, int result) {
        }

        /**
         * 刷牙完成
         * Brushing is done
         *
         * @param totalTime 刷牙总时长  Total brushing time
         * @param leftTime  左边刷牙时间  Brushing time on the left
         * @param rightTime 右边刷牙时间   Brushing time on the right
         * @param mode      刷牙模式 Brushing mode
         * @param battery   电量 Power
         */
        default void onTestFinish(int totalTime, int leftTime, int rightTime, int mode, int battery) {
        }

        /**
         * 试用回调
         * Trial callback
         *
         * @param result 0：设置成功  0: Setting is successful
         *               1：设置失败，原因未知  1: Setting fails, the reason is unknown
         *               2：不支持设置   2: Setting is not supported
         *               3：试用失败，电池电压不足
         *               4：试用失败，正在充电
         *               5：试用失败，正在工作
         *               6: 设备端停止试用(试用完成或者受手动关闭)
         */
        default void onTryOutResult(int result) {
        }

        /**
         * 获取二级档位默认值
         * Get the default value of the second gear
         *
         * @param mode 0x00：不支持 0x00: not supported
         *             0x01-0xfe：工作档位编号 0x01-0xfe: working gear number
         *             0xFF：手动设置档位 0xFF: manual setting of gear
         */
        default void onTwoLevelModeDefault(int mode) {
        }


        /**
         * BLE 实时工作数据上报 0xFC
         *
         * @param mode        模式：
         *                    0x00：关闭电机
         *                    0x01-0xfe：牙刷的模式编码（洁白模式、敏感模式等等）
         *                    0xFF：手动设置档位
         * @param gear        属于档位级别：
         *                    0x00：不支持级别
         *                    0x01：一级档位
         *                    0x02：二级档位
         * @param area        工作分区/阶段
         * @param workTime    已工作时长(单位S)
         * @param defaultTime 默认工作时长（单位 s）
         * @param step        目前在刷的区域；旧固件无该字段时与 area 相同
         */
        default void onBleSendCurGear(int mode, int gear, int area, int workTime, int defaultTime, int step) {
        }


        /**
         * 设备返回历史记录条数
         *
         * @param result 结果 00：成功
         *               01：失败
         * @param num    当前离线历史记录条数
         */
        default void onMcuCallbackOfflineHistoryNum(int result, int num) {
        }


        /**
         * 设备发送的离线历史记录
         *
         * @param createTime  创建时间
         * @param totalTime   总时间 S
         * @param leftTime    左边时间 S
         * @param rightTime   右边时间 S
         * @param mode        模式
         * @param battery     电池
         * @param defaultTime 默认时间 S
         */
        default void onMcuSendOfflineHistory(long createTime, int totalTime, int leftTime, int rightTime, int mode, int battery, int defaultTime) {
        }


        /**
         * 蓝牙返回的数据
         * Data returned by Bluetooth
         *
         * @param data
         */
        default void onShowData(String data) {
        }

        /**
         * 播报语音（语言）
         *
         * @param languageId 0x00：中文；0x02：英文
         */
        default void onDeviceLanguageResult(int languageId) {
        }

        /**
         * 飞溅模式
         *
         * @param status 状态
         */
        default void onAntiSplashModeResult(boolean status) {
        }

        /**
         * 旅行锁 状态
         *
         * @param status 状态
         */
        default void onTravelLockResult(boolean status) {
        }

        /**
         * 四区刷牙结果上报 0x12
         *
         * @param mode            工作档位
         * @param workTime        实际刷牙时长(秒)
         * @param topRightTime    上颚右边部分刷牙时长(秒)
         * @param bottomRightTime 下颚右边部分刷牙时长(秒)
         * @param topLeftTime     上颚左边部分刷牙时长(秒)
         * @param bottomLeftTime  下颚左边部分刷牙时长(秒)
         * @param battery         电量
         * @param defaultTime     默认刷牙时长(秒)
         */
        default void onFourResultData(int mode, int workTime, int topRightTime, int bottomRightTime,
                                      int topLeftTime, int bottomLeftTime, int battery, int defaultTime) {
        }

        /**
         * 六区刷牙结果上报 0xFA
         *
         * @param mode             工作档位
         * @param workTime         实际刷牙时长(秒)
         * @param topMiddleTime    上颚中间刷牙时长(秒)
         * @param bottomMiddleTime 下颚中间刷牙时长(秒)
         * @param topRightTime     上颚右边刷牙时长(秒)
         * @param bottomRightTime  下颚右边刷牙时长(秒)
         * @param topLeftTime      上颚左边刷牙时长(秒)
         * @param bottomLeftTime   下颚左边刷牙时长(秒)
         * @param battery          电量
         * @param defaultTime      默认刷牙时长(秒)
         */
        default void onSixResultData(int mode, int workTime, int topMiddleTime, int bottomMiddleTime,
                                     int topRightTime, int bottomRightTime,
                                     int topLeftTime, int bottomLeftTime,
                                     int battery, int defaultTime) {
        }

        /**
         * 十六面刷牙结果上报 0xFB
         *
         * @param mode                工作档位
         * @param workTime            实际刷牙时长(秒)
         * @param topMiddleOuter      上颚中外面
         * @param bottomMiddleOuter   下颚中外面
         * @param topLeftOuter        上颚左外面
         * @param bottomLeftOuter     下颚左外面
         * @param topRightOuter       上颚右外面
         * @param bottomRightOuter    下颚右外面
         * @param topLeftOcclusal     上颚左咬合面
         * @param topMiddleInner      上颚中内面
         * @param topRightOcclusal    上颚右咬合面
         * @param bottomLeftOcclusal  下颚左咬合面
         * @param bottomMiddleInner   下颚中内面
         * @param bottomRightOcclusal 下颚右咬合面
         * @param topLeftInner        上颚左内面
         * @param bottomLeftInner     下颚左内面
         * @param topRightInner       上颚右内面
         * @param bottomRightInner    下颚右内面
         * @param battery             电量
         * @param defaultTime         默认刷牙时长(秒)
         */
        default void onSixteenResultData(int mode, int workTime,
                                         int topMiddleOuter, int bottomMiddleOuter,
                                         int topLeftOuter, int bottomLeftOuter,
                                         int topRightOuter, int bottomRightOuter,
                                         int topLeftOcclusal, int topMiddleInner, int topRightOcclusal,
                                         int bottomLeftOcclusal, int bottomMiddleInner, int bottomRightOcclusal,
                                         int topLeftInner, int bottomLeftInner,
                                         int topRightInner, int bottomRightInner,
                                         int battery, int defaultTime) {
        }

        /**
         * 模式档位信息
         *
         * @param model   模式
         * @param gearNum 档位数量
         */
        default void onModeGearInfo(int model, int gearNum) {
        }

        /**
         * 设备支持的功能列表
         *
         * @param area         功能分区
         * @param deviceSwitch 设备开关，bit0
         * @param gearSwitch   档位，bit1
         * @param tryOutSwitch 试用，bit2
         * @param customGear   自定义档位，bit3
         * @param travelLock   旅行锁，bit4
         * @param antiSplash   防飞溅，bit5
         */
        default void onSupportedFunList(int area, boolean deviceSwitch, boolean gearSwitch, boolean tryOutSwitch, boolean customGear, boolean travelLock, boolean antiSplash) {
        }


    }


    /**
     * 获取支持的档位 A6指令  0x36
     * Supported unit
     */
    public void getSupportGears() {
        byte[] bytes = new byte[2];
        bytes[0] = ToothBrushBleCmd.GET_TOOTHBRUSH_GEARS;
        bytes[1] = 0x01;
        sendA6(bytes);
    }

    /**
     * 获取到电量
     * Get power
     */
    public void getBattery() {
        sendA6(BleSendCmdUtil.getInstance().getMcuBatteryStatus());
    }

    /**
     * 获取默认模式和时长
     * Get the default mode and duration
     */
    public void getDefaultGearAndDuration() {
        byte[] bytes = new byte[1];
        bytes[0] = ToothBrushBleCmd.GET_TOOTHBRUSH_TIME_GEARS;
        sendA7(bytes);

    }


    /**
     * 设置试用 0x06
     * Set up trial
     *
     * @param model 0x00：关闭电机（关闭点击、取消试用）
     *              0x01-0xfe：牙刷的模式编码
     *              0xFF：手动设置模式
     * @param level 0x00：不支持级别
     *              0x01：一级档位
     *              0x02：二级档位
     * @param hz    频率
     * @param duty  占空比
     */
    public void setTryOut(int model, int level, int hz, int duty) {
        byte[] bytes = new byte[14];
        bytes[0] = ToothBrushBleCmd.THE_TRIAL_ORDER;
        bytes[1] = (byte) model;
        bytes[2] = (byte) level;
        bytes[3] = (byte) 0xFF;
        bytes[4] = (byte) (hz >> 8);
        bytes[5] = (byte) hz;
        bytes[6] = (byte) duty;
        bytes[7] = (byte) 0;
        bytes[8] = (byte) 0;
        bytes[9] = (byte) 0;
        bytes[10] = (byte) 0;
        bytes[11] = (byte) 0;
        bytes[12] = (byte) 0;
        bytes[13] = (byte) 0;
        sendA7(bytes);


    }

    /**
     * 设置默认刷牙时长和工作档位 0x02
     * Set the default
     */
    public void setDefault(int time, int mode, int level) {
        byte[] bytes = new byte[5];
        bytes[0] = ToothBrushBleCmd.SET_TOOTHBRUSH_TIME_GEARS;
        bytes[1] = (byte) (time >> 8);
        bytes[2] = (byte) time;
        bytes[3] = (byte) mode;
        bytes[4] = (byte) level;
        sendA7(bytes);

    }

    /**
     * APP下发数据上报完成 0xFE
     * Successfully sent data and reported
     */
    public void testFinishSuccess() {
        byte[] bytes = new byte[2];
        bytes[0] = (byte) ToothBrushBleCmd.ISSUE_DATA_REPORT_COMPLETED;
        bytes[1] = 0x01;
        sendA7(bytes);

    }

    /**
     * APP 设置二级档位默认值 0x0C
     * Set the default value of the second gear
     */
    public void setTwoLevelDefault(int modeId) {
        byte[] bytes = new byte[2];
        bytes[0] = ToothBrushBleCmd.SET_SECOND_GEARS;
        bytes[1] = (byte) modeId;
        sendA7(bytes);

    }

    /**
     * APP 获取二级档位默认值 0x0D
     */
    public void getTwoLevelDefault() {
        byte[] bytes = new byte[1];
        bytes[0] = ToothBrushBleCmd.GET_SECOND_GEARS;
        sendA7(bytes);
    }


    /**
     * 获取播报语音（语言） 0x0E
     */
    public void getDeviceLanguage() {
        byte[] bytes = new byte[1];
        bytes[0] = ToothBrushBleCmd.DEVICE_LANGUAGE;
        sendA7(bytes);
    }

    /**
     * 设置播报语音（语言） 0x0E
     *
     * @param languageId 0x00：中文；0x02：英文
     */
    public void setDeviceLanguage(int languageId) {
        byte[] bytes = new byte[2];
        bytes[0] = ToothBrushBleCmd.DEVICE_LANGUAGE;
        bytes[1] = (byte) languageId;
        sendA7(bytes);
    }

    /**
     * 获取防飞溅模式 0x11
     */
    public void getAntiSplashMode() {
        byte[] bytes = new byte[1];
        bytes[0] = ToothBrushBleCmd.ANTI_SPLASH_MODE;
        sendA7(bytes);
    }

    /**
     * 防飞溅模式 开关 0x11
     *
     * @param status 状态 0：开启放飞溅
     *               1：关闭防飞溅
     */
    public void setAntiSplashMode(boolean status) {
        byte[] bytes = new byte[2];
        bytes[0] = ToothBrushBleCmd.ANTI_SPLASH_MODE;
        bytes[1] = status ? (byte) 0x00 : (byte) 0x01;
        sendA7(bytes);
    }

    /**
     * 设置旅行锁 0x0F
     *
     * @param status 状态 0：开启
     *               1: 关闭
     */
    public void setTravelLock(boolean status) {
        byte[] bytes = new byte[2];
        bytes[0] = ToothBrushBleCmd.TRAVEL_LOCK;
        bytes[1] = status ? (byte) 0x00 : (byte) 0x01;
        sendA7(bytes);
    }


    /**
     * APP查询指定模式档位信息 0x10
     */
    public void getModeGearInfo(int model) {
        byte[] bytes = new byte[2];
        bytes[0] = ToothBrushBleCmd.GET_MODE_GEAR_INFO;
        bytes[1] = (byte) model;
        sendA7(bytes);
    }

    /**
     * 获取支持的功能列表 0x80
     */
    public void getSupportedFunList() {
        byte[] bytes = new byte[2];
        bytes[0] = (byte) ToothBrushBleCmd.GET_SUPPORTED_FEATURES;
        sendA7(bytes);
    }

    /**
     * 开始刷牙 0x0B
     * Get the default value of the second gear
     */
    public void starTooth() {
        byte[] bytes = new byte[1];
        bytes[0] = ToothBrushBleCmd.START_CLOSE_TOOTHBRUSH;
        sendA7(bytes);
    }

    /**
     * 设置手动模式的参数
     * Set the parameters of manual mode
     */
    public void setManualParameter(int hz, int duty, int time) {
        byte[] bytes = new byte[7];
        bytes[0] = ToothBrushBleCmd.SET_MANUAL_MODE;
        bytes[1] = 0x00;
        bytes[2] = (byte) (hz >> 8);
        bytes[3] = (byte) hz;
        bytes[4] = (byte) duty;
        bytes[5] = (byte) (time >> 8);
        bytes[6] = (byte) time;
        sendA7(bytes);
    }


    /**
     * 获取手动模式的参数 0x0A
     * Get the parameters of manual mode
     */
    public void getManualParameter() {
        byte[] bytes = new byte[1];
        bytes[0] = ToothBrushBleCmd.GET_MANUAL_MODE;
        sendA7(bytes);
    }


    /**
     * 查询BLE工作状态 0xFC
     */
    public void getBrushWorkStatus() {
        byte[] bytes = new byte[1];
        bytes[0] = (byte) ToothBrushBleCmd.REPORT_CURRENT_GEARS_BLE;
        sendA7(bytes);
    }


    /**
     * APP 请求授权  0x7F
     * Request authorization
     *
     * @param toothbrushId 时间搓
     */
    public void requestToken(long toothbrushId) {
        //long 长度8 byte  时间搓是6个byte 所以去后面6位
        byte[] timeByte = long2Bytes(toothbrushId);
        byte[] bytes = new byte[7];
        bytes[0] = ToothBrushBleCmd.REQUEST_TOKEN;
        bytes[1] = timeByte[2];
        bytes[2] = timeByte[3];
        bytes[3] = timeByte[4];
        bytes[4] = timeByte[5];
        bytes[5] = timeByte[6];
        bytes[6] = timeByte[7];
        sendA6(bytes);

    }


    /**
     * 0xC0
     * APP请求获取离线历史记录条数 0x11
     */
    public void appRequestOfflineHistoryNum() {
        byte[] bytes = new byte[2];
        bytes[0] = (byte) ToothBrushBleCmd.REQUEST_CODE;
        bytes[1] = (byte) ToothBrushBleCmd.REQUEST_OFFLINE_HISTORY_NUM;
        sendA6(bytes);
    }


    /**
     * 0xC0
     * APP请求获取离线历史记录 0x12
     */
    public void appRequestReceiveOfflineHistory() {
        byte[] bytes = new byte[2];
        bytes[0] = (byte) ToothBrushBleCmd.REQUEST_CODE;
        bytes[1] = (byte) ToothBrushBleCmd.REQUEST_RECEIVE_OFFLINE_HISTORY;
        sendA6(bytes);
    }

    /**
     * 0xC0
     * APP请求取消获取离线历史记录 0x13
     */
    public void appRequestCancelOfflineHistory() {
        byte[] bytes = new byte[2];
        bytes[0] = (byte) ToothBrushBleCmd.REQUEST_CODE;
        bytes[1] = (byte) ToothBrushBleCmd.REQUEST_CANCEL_OFFLINE_HISTORY;
        sendA6(bytes);
    }


    /**
     * 0xC0
     * APP请求下一条离线历史记录 0x16
     * APP请求离线历史记录后,设备只会返回一条,需要APP根据总条数获取一下条
     */
    public void appNextOfflineHistory() {
        byte[] bytes = new byte[3];
        bytes[0] = (byte) ToothBrushBleCmd.REQUEST_CODE;
        bytes[1] = (byte) ToothBrushBleCmd.MCU_SEND_OFFLINE_HISTORY_STATE;
        bytes[2] = 0x02;
        sendA6(bytes);
    }

    /**
     * 0xC0
     * APP请求清空离线历史记录 0x14
     */
    public void appRequestClearOfflineHistory() {
        byte[] bytes = new byte[2];
        bytes[0] = (byte) ToothBrushBleCmd.REQUEST_CODE;
        bytes[1] = (byte) ToothBrushBleCmd.REQUEST_CLEAR_OFFLINE_HISTORY;
        sendA6(bytes);
    }

    /**
     * APP同步系统时间
     */
    public void appSyncTime() {
        sendData(new SendBleBean(BleSendCmdUtil.getInstance().setSysTime(true)));
    }


    /**
     * MCU回复请求离线历史记录条数结果 0x11
     *
     * @param hex hex
     */
    public void mcuCallbackOfflineHistoryNum(byte[] hex) {
        int result = hex[2] & 0xFF;
        int num = hex[3] & 0xFF;
        if (mOnBleToothBrushCallback != null) {
            mOnBleToothBrushCallback.onMcuCallbackOfflineHistoryNum(result, num);
        }
    }


    /**
     * MCU发送离线历史记录 0x15
     *
     * @param hex hex
     */
    public void mcuSendOfflineHistory(byte[] hex) {
        int year = (hex[2] & 0xFF) + 2000;
        int month = hex[3] & 0xFF;
        int day = hex[4] & 0xFF;
        int hour = hex[5] & 0xFF;
        int minute = hex[6] & 0xFF;
        int second = hex[7] & 0xFF;
        int mode = hex[8] & 0xFF;//工作档位
        int totalTime = ((hex[9] & 0xFF) << 8) | (hex[10] & 0xFF);//工作总时长
        int leftTime = ((hex[11] & 0xFF) << 8) | (hex[12] & 0xFF);//左边工作时长
        int rightTime = ((hex[13] & 0xFF) << 8) | (hex[14] & 0xFF);//右边工作时长
        int battery = hex[15] & 0xFF;//电池电量
        int defaultTime = -1;//默认工作总时长
        if (hex.length >= 18) {
            defaultTime = ((hex[16] & 0xFF) << 8) + (hex[17] & 0xFF);
        }

        Calendar calendar = Calendar.getInstance();
        calendar.set(year, month - 1, day, hour, minute, second);
        long createTime = calendar.getTimeInMillis();
        if (mOnBleToothBrushCallback != null) {
            mOnBleToothBrushCallback.onMcuSendOfflineHistory(createTime, totalTime, leftTime, rightTime, mode, battery, defaultTime);
        }
    }


    private byte[] long2Bytes(long num) {
        byte[] byteNum = new byte[8];
        for (int ix = 0; ix < 8; ++ix) {
            int offset = 64 - (ix + 1) * 8;
            byteNum[ix] = (byte) ((num >> offset) & 0xFF);
        }
        return byteNum;
    }


    //--------------wifi----------------

    /**
     * 设置连接的wifi的mac和密码
     *
     * @param mac mac
     * @param pwd 密码
     */
    public void setConnectWifiMac(String mac, String pwd) {
        if (mWifiBleDeviceData != null) {
            mWifiBleDeviceData.setConnectWifiMac(mac, pwd);
        }
    }

    /**
     * 发起连接
     */
    public void setConnectWifi() {
        if (mWifiBleDeviceData != null) {
            mWifiBleDeviceData.setConnectWifi();
        }
    }

    /**
     * 扫描wifi
     */
    public void scanWifi() {
        if (mWifiBleDeviceData != null) {
            mWifiBleDeviceData.getWifiList();
        }
    }

    /**
     * 获取wifi当前状态
     */
    public void getWifiCurrentState() {
        if (mWifiBleDeviceData != null) {
            mWifiBleDeviceData.getWifiCurrentState();
        }
    }

    /**
     * 获取到设备id
     */
    public void getDeviceId() {
        if (mWifiBleDeviceData != null) {
            mWifiBleDeviceData.getDeviceId();
        }
    }

    /**
     * 当前连接wifi的名称
     */
    public void getConnectWifiName() {
        if (mWifiBleDeviceData != null) {
            mWifiBleDeviceData.getConnectWifiSsid();
        }
    }

    /**
     * 断开wifi连接
     */
    public void disconnectWifi() {
        if (mWifiBleDeviceData != null) {
            mWifiBleDeviceData.setDisconnectWifi();
        }
    }

    /**
     * 设置服务信息
     *
     * @param ip   ip 例:www.google.com
     * @param port 端口 例:80
     * @param path 路径 :/api/v1/device
     */
    public void setServiceInfo(String ip, int port, String path) {
        if (mWifiBleDeviceData != null) {
            mWifiBleDeviceData.setServiceInfo(ip, port, path);
        }
    }

    /**
     * 获取服务信息
     */
    public void getServiceInfo() {
        if (mWifiBleDeviceData != null) {
            mWifiBleDeviceData.getServerInfo();
        }
    }

    /**
     * 获取 WifiBleDeviceData 实例
     */
    public WifiBleDeviceData getWifiBleDeviceData() {
        return mWifiBleDeviceData;
    }

    /**
     * 发送A6指令
     *
     * @param bytes byte[]
     */
    public void sendA6(byte[] bytes) {
        SendBleBean sendBleBean = new SendBleBean();
        sendBleBean.setHex(bytes);
        sendData(sendBleBean);
    }


    /**
     * 发送A7指令
     *
     * @param bytes byte[]
     */
    public void sendA7(byte[] bytes) {
        SendMcuBean sendMcuBean = new SendMcuBean();
        sendMcuBean.setHex(mCid, bytes);
        sendData(sendMcuBean);
    }
}
