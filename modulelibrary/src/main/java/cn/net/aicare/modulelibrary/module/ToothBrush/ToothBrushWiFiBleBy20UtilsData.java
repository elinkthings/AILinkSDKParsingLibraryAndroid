package cn.net.aicare.modulelibrary.module.ToothBrush;


import com.pingwang.bluetoothlib.config.CmdConfig;
import com.pingwang.bluetoothlib.device.BaseBleDeviceData;
import com.pingwang.bluetoothlib.device.BleDevice;
import com.pingwang.bluetoothlib.device.BleSendCmdUtil;
import com.pingwang.bluetoothlib.device.SendBleBean;
import com.pingwang.bluetoothlib.device.SendMcuBean;
import com.pingwang.bluetoothlib.device.wifibleDevice.WifiBleDeviceData;
import com.pingwang.bluetoothlib.listener.OnBleMtuListener;
import com.pingwang.bluetoothlib.listener.OnBleOtherDataListener;
import com.pingwang.bluetoothlib.listener.OnBleVersionListener;
import com.pingwang.bluetoothlib.listener.OnMcuParameterListener;
import com.pingwang.bluetoothlib.utils.BleLog;
import com.pingwang.bluetoothlib.utils.BleStrUtils;

import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;


/**
 * wifi+ble牙刷工具数据
 *
 * @author xing
 * @date 2025/07/12
 */
public class ToothBrushWiFiBleBy20UtilsData extends BaseBleDeviceData implements OnBleOtherDataListener, WifiBleDeviceData.OnWiFiBleCallback {

    public final static int TOOTHBRUSH_WIFI_BLE = 0x0012;
    private BleDevice mBleDevice = null;
    private int mCid = TOOTHBRUSH_WIFI_BLE;
    private volatile static ToothBrushWiFiBleBy20UtilsData bodyFatBle = null;
    private WifiBleDeviceData mWifiBleDeviceData;
    private int mMtu = 20;


    private ToothBrushWiFiBleBy20UtilsData(BleDevice bleDevice, OnBleToothBrushCallback onBleToothBrushCallback, WifiBleDeviceData.OnWiFiBleCallback onWiFiBleCallback) {
        super(bleDevice);
        mBleDevice = bleDevice;
        bleDevice.setMtu(517);
        bleDevice.setOnBleOtherDataListener(this);
        bleDevice.setOnBleMtuListener(new OnBleMtuListener() {
            @Override
            public void onMtuAvailable(int mtu) {
                BleLog.i("请求的MTU="+mtu);
                mMtu = mtu;
            }
        });
        mWifiBleDeviceData = WifiBleDeviceData.getInstance(bleDevice);
        mWifiBleDeviceData.addOnWiFiBleCallback(onWiFiBleCallback);
        this.mOnBleToothBrushCallback = onBleToothBrushCallback;


        mBleDevice.setOnBleVersionListener(new OnBleVersionListener() {
            @Override
            public void onBmVersion(String version) {
                //蓝牙版本号
                if (onBleToothBrushCallback != null) {
                    onBleToothBrushCallback.onVersion(version);
                }
            }
        });
        bleDevice.setOnMcuParameterListener(new OnMcuParameterListener() {
            @Override
            public void onMcuBatteryStatus(int status, int battery) {
                if (onBleToothBrushCallback != null) {
                    onBleToothBrushCallback.onGetBattery(status, battery);
                }
            }
        });

    }

    public static ToothBrushWiFiBleBy20UtilsData getInstance() {
        return bodyFatBle;
    }

    /**
     * wifi+ble
     *
     * @param bleDevice         {@link BleDevice} 蓝牙设备
     * @param bleCallback       {@link OnBleToothBrushCallback} 牙刷接口回调
     * @param onWiFiBleCallback {@link WifiBleDeviceData.OnWiFiBleCallback} 关于wifi配网部分接口回调
     */
    public static void init(BleDevice bleDevice, OnBleToothBrushCallback bleCallback, WifiBleDeviceData.OnWiFiBleCallback onWiFiBleCallback) {
        bodyFatBle = new ToothBrushWiFiBleBy20UtilsData(bleDevice, bleCallback, onWiFiBleCallback);
    }

    /**
     * 初始化
     *
     * @param bleDevice   蓝牙操作类
     * @param bleCallback 蓝牙基础回调接口
     */
    public static void init(BleDevice bleDevice, OnBleToothBrushCallback bleCallback) {
        init(bleDevice, bleCallback, null);
    }

    /**
     * 初始化
     *
     * @param bleDevice {@link BleDevice} 蓝牙设备
     */
    public static void init(BleDevice bleDevice) {
        init(bleDevice, null);
    }


    /**
     * 获取到蓝牙设备对象
     *
     * @return 蓝牙设备
     */
    public BleDevice getBleDevice() {
        WeakReference weakReference = new WeakReference(mBleDevice);
        return (BleDevice) weakReference.get();
    }

    @Override
    public void onNotifyOtherData(String uuid, byte[] data) {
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
                    int type = ((data[1] & 0xff) << 8) + (data[2] & 0xff);
                    byte[] returnData = new byte[two];
                    System.arraycopy(data, startIndex, returnData, 0, two);
                    onNotifyData(returnData, type);
                }
            }
        }
    }

    @Override
    public void onNotifyData(String uuid, byte[] bytes, int type) {

        if (mOnBleToothBrushCallback != null) {
            mOnBleToothBrushCallback.onShowData("蓝牙返回的A7: " + BleStrUtils.byte2HexStr(bytes));
        }
        switch (bytes[0]) {
            case ToothBrushWifiBleBy20Cmd.GET_TOOTHBRUSH_TIME_GEARS:
                if (bytes.length >= 5) {
                    int highTime = (bytes[1] & 0xff) << 8;
                    int lowTime = bytes[2] & 0xff;
                    int gears = bytes[3] & 0xff;
                    int gearsfrom = bytes[4] & 0xff;
                    if (mOnBleToothBrushCallback != null) {
                        mOnBleToothBrushCallback.onGetDefaultGearAndDuration(highTime + lowTime, gears, gearsfrom);
                    }
                }
                break;
            case ToothBrushWifiBleBy20Cmd.SET_TOOTHBRUSH_TIME_GEARS:
            case ToothBrushWifiBleBy20Cmd.SET_MANUAL_MODE:
                if (bytes.length >= 2) {
                    if (mOnBleToothBrushCallback != null) {
                        mOnBleToothBrushCallback.onSetDefaultModeAndManualModeResult(bytes[0], bytes[1] & 0xff);
                    }

                }
                break;
            case ToothBrushWifiBleBy20Cmd.GET_MANUAL_MODE:
                if (bytes.length >= 7) {
                    int hzH = (bytes[2] & 0xff) << 8;
                    int hzl = bytes[3] & 0xff;
                    int duty = bytes[4] & 0xff;
                    int timeH = (bytes[5] & 0xff) << 8;
                    int timeL = bytes[6] & 0xff;
                    if (mOnBleToothBrushCallback != null) {
                        mOnBleToothBrushCallback.onGetManualParameter(timeH + timeL, hzH + hzl, duty);
                    }
                }
                break;
            case (byte) ToothBrushWifiBleBy20Cmd.BRUSH_TEETH_TO_COMPLETE:
                if (bytes.length >= 9) {
                    int mode = bytes[1] & 0xff;
                    int timeH = (bytes[2] & 0xff) << 8;
                    int timeL = bytes[3] & 0xff;
                    int lTimeH = (bytes[4] & 0xff) << 8;
                    int lTimeL = bytes[5] & 0xff;
                    int rTimeH = (bytes[6] & 0xff) << 8;
                    int rTimeL = bytes[7] & 0xff;
                    int battery = bytes[8] & 0xff;
                    if (mOnBleToothBrushCallback != null) {
                        mOnBleToothBrushCallback.onTestFinish(timeH + timeL, lTimeH + lTimeL, rTimeH + rTimeL, mode, battery);
                    }
                }

                break;
            case ToothBrushWifiBleBy20Cmd.THE_TRIAL_ORDER:
                //试用指令
                if (bytes.length >= 2) {
                    if (mOnBleToothBrushCallback != null) {
                        mOnBleToothBrushCallback.onTryOutResult(bytes[1] & 0xff);
                    }
                }
                break;
            case ToothBrushWifiBleBy20Cmd.GET_SECOND_GEARS:
                if (bytes.length >= 2) {
                    if (mOnBleToothBrushCallback != null) {
                        mOnBleToothBrushCallback.onTwoLevelModeDefault(bytes[1] & 0xff);
                    }
                }

            case ToothBrushWifiBleBy20Cmd.GET_API_KEY:
                int indexGet = (bytes[1] >> 4) & 0x0F;
                int sizeGet = bytes[1] & 0x0F;
                byte[] apiKeyB = new byte[bytes.length - 2];
                getApiKeyList.add(apiKeyB);
                if (indexGet == sizeGet) {
                    //接收完成
                    String apiKey = new String(BleStrUtils.concatenateByteArrays(getApiKeyList), StandardCharsets.UTF_8);
                    if (mOnBleToothBrushCallback != null) {
                        mOnBleToothBrushCallback.onGetApiKey(apiKey);
                    }
                    getApiKeyList.clear();
                }
                break;

            case ToothBrushWifiBleBy20Cmd.SET_API_KEY:
                int indexSet = (bytes[1] >> 4) & 0x0F;
                int sizeSet = bytes[1] & 0x0F;
                if (indexSet == sizeSet) {
                    //发送完成
                    if (mOnBleToothBrushCallback != null) {
                        mOnBleToothBrushCallback.onSetApiKey(true);
                    }
                    setApiKeyList.clear();
                }
                break;

            default:
                break;
        }
    }


    @Override
    public void onNotifyDataA6(String uuid, byte[] hex) {
        if (mOnBleToothBrushCallback != null) {
            mOnBleToothBrushCallback.onShowData("蓝牙返回的A6: " + BleStrUtils.byte2HexStr(hex));
        }
        switch (hex[0]) {
            case (byte) ToothBrushWifiBleBy20Cmd.GET_TOOTHBRUSH_GEARS:
                disposeSupportGears(hex);
                break;
            case ToothBrushWifiBleBy20Cmd.REQUEST_TOKEN:
                int result = hex[1] & 0xff;
                if (mOnBleToothBrushCallback != null) {
                    mOnBleToothBrushCallback.onGetTokenResult(result);
                }
                break;
            case (byte) 0x91:
                //响应OTA结果
                if (mOnBleToothBrushCallback != null) {
                    mOnBleToothBrushCallback.onOTA(hex[1] & 0xff);
                }
                break;

            default:

                break;
        }
    }

    /**
     * 解析支持的档位
     *
     * @param hex 十六进制
     */
    private void disposeSupportGears(byte[] hex) {
        if (hex.length > 4 && hex[1] == 0x01) {
            int stair = hex[2] & 0xff;
            int secondLevel = hex[3] & 0xff;
            List<Integer> stairs = new ArrayList<>();
            List<Integer> secondLevels = new ArrayList<>();
            if (hex.length >= 4 + stair) {
                for (int i = 0; i < stair; i++) {
                    stairs.add((int) hex[i + 4] & 0xff);
                }
            }
            if (hex.length >= 4 + stair + secondLevel) {
                for (int i = 0; i < secondLevel; i++) {
                    secondLevels.add((int) hex[i + 4 + stair] & 0xff);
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
         * @param Version
         */
        void onVersion(String Version);

        /**
         * 牙刷支持的档位
         * Gear supported by toothbrush
         *
         * @param staif       一级档位 First gear
         * @param secondLevel 二级档位 Second gear
         */
        void onGetSupportGears(List<Integer> staif, List<Integer> secondLevel);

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
        void onGetBattery(int batteryStatus, int batteryQuantity);

        /**
         * 获得到默认的刷牙档位和时长
         * Get the default brushing position and duration
         *
         * @param time     刷牙时长 Brushing time
         * @param gear     刷牙档位  Brushing gear
         * @param gearFrom 刷牙档位级别  Brushing gear level
         */
        void onGetDefaultGearAndDuration(int time, int gear, int gearFrom);

        /**
         * 请求授权的回调
         * Callback to request authorization
         *
         * @param result 0：没有 1：已经授权 2：不需要授权 3：授权成功 {@link ToothBrushWifiBleBy20Cmd#NO_TOKEN}
         */
        void onGetTokenResult(int result);

        /**
         * 获取手动档位的参数
         * Get the parameters of manual gear
         *
         * @param time 时长  duration
         * @param hz   频率  frequency
         * @param duty 占空比 Duty cycle
         */
        void onGetManualParameter(int time, int hz, int duty);

        /**
         * 设置默认档位和手动模式结果回调
         *
         * @param type   类型 {@link ToothBrushWifiBleBy20Cmd#SET_TOOTHBRUSH_TIME_GEARS, ToothBrushWifiBleBy20Cmd#SET_MANUAL_MODE}
         * @param result 0：设置成功 1：设置失败 2：不支持设置
         */
        void onSetDefaultModeAndManualModeResult(byte type, int result);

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
        void onTestFinish(int totalTime, int leftTime, int rightTime, int mode, int battery);

        /**
         * 试用回调
         * Trial callback
         *
         * @param result 0：设置成功  0: Setting is successful
         *               1：设置失败，原因未知  1: Setting fails, the reason is unknown
         *               2：不支持设置   2: Setting is not supported
         */
        void onTryOutResult(int result);

        /**
         * 获取二级档位默认值
         * Get the default value of the second gear
         *
         * @param mode 0x00：不支持 0x00: not supported
         *             0x01-0xfe：工作档位编号 0x01-0xfe: working gear number
         *             0xFF：手动设置档位 0xFF: manual setting of gear
         */
        void onTwoLevelModeDefault(int mode);

        /**
         * 蓝牙返回的数据
         * Data returned by Bluetooth
         *
         * @param data
         */
        void onShowData(String data);

        void onOTA(int status);


        default void onSetApiKey(boolean result) {
        }

        default void onGetApiKey(String apiKey) {
        }

    }


    private OnBleToothBrushWiFiCallback mOnBleToothBrushWiFiCallback;

    public interface OnBleToothBrushWiFiCallback {


        /**
         * 查询蓝牙和wifi状态
         * Check Bluetooth and wifi status
         *
         * @param blestatus  蓝牙状态 0 无连接 1：已连接 2：配对完成
         *                   Bluetooth status0 No connection 1: Connected 2: Pairing completed
         * @param wifistatus wifi状态 0：没连接热点；1：尝试连接热点，但是失败，连接时密码错误、热点信号不好、主动断开都会是这个状态；2：连接的热点无网络或者信号不好；3：成功连接上热点；4：有热点信息，还没连接
         *                   wifi status 0: No hotspot connection; 1: Attempt to connect to the hotspot, but failure, wrong password when connecting, bad hotspot signal, active disconnection will
         *                   be this state; 2: No connection to the hotspot or signal ; 3: Successfully connected to the hotspot; 4: There is hotspot information, not connected yet
         * @param workstatus 工作状态 0：唤醒 1：进入休眠 2：模块准备就绪
         *                   working status 0: wake up 1: go to sleep 2: module is ready
         */
        void OnBleAndWifiStatus(int blestatus, int wifistatus, int workstatus);

        /**
         * 扫描wifi状态
         * Scan wifi status
         *
         * @param Status {@link ToothBrushWifiBleBy20Cmd#STATUS_SUCCESS} 0x00：成功 0x01：失败 0x02：不支持
         *               0x00: success 0x01: failure 0x02: not supported
         */
        void OnWifiScanStatus(int Status);

        /**
         * 扫描到的wifi名称
         * Scanned wifi name
         *
         * @param no   wifi编号 跟wifi信息的编号一致
         *             wifi number is consistent with wifi information number
         * @param name wifi名称
         *             wifi name
         */
        void OnWifiListName(int no, String name);

        /**
         * 扫描到的wifi信息
         * Scanned wifi information
         *
         * @param no         wifi编号 跟wifi名称的编号一致
         *                   wifi number is consistent with the number of wifi name
         * @param mac        wifi的mac地址
         *                   wifi mac address
         * @param db         wifi的信号强度
         *                   he signal strength of wifi
         * @param type       wifi安全类型 0x00：开放 0x01：WEP 0x02：WPA_PSK 0x03：WPA2_PSK 0x04：WPA_WPA_2_PSK 0x05：WPA2_ENTERPRISE
         *                   wifi security type 0x00: open 0x01: WEP 0x02: WPA_PSK 0x03: WPA2_PSK 0x04: WPA_WPA_2_PSK 0x05: WPA2_ENTERPRISE
         * @param wifistatus wifi的状态 0x00：陌生wifi 0x01：保存过密码的wifi 0x02：目前连接着的wifi
         *                   wifi status 0x00: unfamiliar wifi 0x01: password saved wifi 0x02: currently connected wifi
         */
        void OnWifiListInfo(int no, String mac, int db, int type, int wifistatus);

        /**
         * 当前连接的wifi名称
         * The name of the currently connected wifi
         *
         * @param name wifi名称  wifi name
         */
        void OnWifiCurrentConnect(String name);


        /**
         * 扫描wifi结束
         * End of scanning wifi
         *
         * @param wifiNum 扫描的的wifi数量 The number of wifi scanned
         */
        void OnWifiScanFinish(int wifiNum);

        /**
         * 设置wifimac ,密码和连接或断开的回调
         * Set callback for wifimac, password and connection or disconnection
         *
         * @param type   设置的类型 0x84 设置 wifimac 0x86 设置wifi密码 0x88 断开或者连接
         *               ype Set type 0x84 Set wifimac 0x86 Set wifi password 0x88 Disconnect or connect
         * @param status {@link ToothBrushWifiBleBy20Cmd#STATUS_SUCCESS} 0x00：成功 0x01：失败 0x02：不支持
         *               0x00: success 0x01: failure 0x02: not supported
         */
        void OnSetWifiNameOrPwdOrConnectCallback(int type, int status);

        /**
         * 获取已设置的wifi的Mac
         * Get Mac with wifi set
         *
         * @param mac wifiMac地址
         *            wifiMac address
         */
        void getSelectWifiMac(String mac);

        /**
         * 获取已设置的wifi密码
         * Get Password with wifi set
         *
         * @param paw wifi密码  Password
         */
        void getSelectWifiPaw(String paw);

        /**
         * 获取到did号
         * Get did
         *
         * @param did did
         */
        void getDid(long did);
    }


    /**
     * 获取支持的单位 A6指令
     * Supported unit
     */
    public void getSupportGears() {

        byte[] bytes = new byte[2];
        bytes[0] = ToothBrushWifiBleBy20Cmd.GET_TOOTHBRUSH_GEARS;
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
        bytes[0] = ToothBrushWifiBleBy20Cmd.GET_TOOTHBRUSH_TIME_GEARS;
        sendA7(bytes);

    }


    /**
     * 设置OTA
     */
    public void setOta() {
//        91 01
        byte[] bytes = new byte[2];
        bytes[0] = (byte) 0x91;
        bytes[1] = 0x01;
        sendA6(bytes);
    }


    /**
     * 设置试用
     * Set up trial
     */
    public void setTryOut(int id, int level, int hz, int duty) {
        byte[] bytes = new byte[14];
        bytes[0] = ToothBrushWifiBleBy20Cmd.THE_TRIAL_ORDER;
        bytes[1] = (byte) id;
        bytes[2] = (byte) level;
        bytes[3] = (byte) 0xff;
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
     * 设置默认
     * Set the default
     *
     * @param time  时间 秒
     * @param mode  模式 模式
     * @param level 等级 模式在什么等级
     */
    public void setDefault(int time, int mode, int level) {
        byte[] bytes = new byte[5];
        bytes[0] = ToothBrushWifiBleBy20Cmd.SET_TOOTHBRUSH_TIME_GEARS;
        bytes[1] = (byte) (time >> 8);
        bytes[2] = (byte) time;
        bytes[3] = (byte) mode;
        bytes[4] = (byte) level;

        sendA7(bytes);

    }

    /**
     * 下发数据上报成功
     * Successfully sent data and reported
     */
    public void testFinishSuccess() {
        byte[] bytes = new byte[2];
        bytes[0] = (byte) ToothBrushWifiBleBy20Cmd.ISSUE_DATA_REPORT_COMPLETED;
        bytes[1] = 0x01;
        sendA7(bytes);

    }

    /**
     * APP 设置二级档位默认值
     * Set the default value of the second gear
     */
    public void setTwoLevelDefault(int modeId) {
        byte[] bytes = new byte[2];
        bytes[0] = ToothBrushWifiBleBy20Cmd.SET_SECOND_GEARS;
        bytes[1] = (byte) modeId;
        sendA7(bytes);

    }

    /**
     * APP 获取二级档位默认值
     */
    public void getTwoLevelDefault() {
        byte[] bytes = new byte[1];
        bytes[0] = ToothBrushWifiBleBy20Cmd.GET_SECOND_GEARS;
        sendA7(bytes);
    }


    /**
     * 开始刷牙
     * Get the default value of the second gear
     */
    public void starTooth() {
        byte[] bytes = new byte[1];
        bytes[0] = ToothBrushWifiBleBy20Cmd.START_CLOSE_TOOTHBRUSH;
        sendA7(bytes);
    }

    /**
     * 设置手动模式的参数
     * Set the parameters of manual mode
     */
    public void setManualParameter(int hz, int duty, int time) {
        byte[] bytes = new byte[7];
        bytes[0] = ToothBrushWifiBleBy20Cmd.SET_MANUAL_MODE;
        bytes[1] = 0x00;
        bytes[2] = (byte) (hz >> 8);
        bytes[3] = (byte) hz;
        bytes[4] = (byte) duty;
        bytes[5] = (byte) (time >> 8);
        bytes[6] = (byte) time;
        sendA7(bytes);
    }


    /**
     * 获取手动模式的参数
     * Get the parameters of manual mode
     */
    public void getManualParameter() {
        byte[] bytes = new byte[1];
        bytes[0] = ToothBrushWifiBleBy20Cmd.GET_MANUAL_MODE;

        sendA7(bytes);


    }

    /**
     * APP 请求授权 Payload
     * Request authorization
     *
     * @param toothbrushId 时间搓
     */
    public void requestToken(long toothbrushId) {
        //long 长度8 byte  时间搓是6个byte 所以去后面6位
        byte[] timebyte = long2Bytes(toothbrushId);
        byte[] bytes = new byte[7];
        bytes[0] = ToothBrushWifiBleBy20Cmd.REQUEST_TOKEN;
        bytes[1] = timebyte[2];
        bytes[2] = timebyte[3];
        bytes[3] = timebyte[4];
        bytes[4] = timebyte[5];
        bytes[5] = timebyte[6];
        bytes[6] = timebyte[7];
        sendA6(bytes);

    }

    private byte[] long2Bytes(long num) {
        byte[] byteNum = new byte[8];
        for (int ix = 0; ix < 8; ++ix) {
            int offset = 64 - (ix + 1) * 8;
            byteNum[ix] = (byte) ((num >> offset) & 0xff);
        }
        return byteNum;
    }

    private List<byte[]> setApiKeyList = new ArrayList<>();
    private List<byte[]> getApiKeyList = new ArrayList<>();

    public void setApiKey(String apiKey) {
        byte[] bytes = apiKey.getBytes(StandardCharsets.US_ASCII);
        int lengthAll = mMtu - 8;//减去包头包尾校验和 指令type
        List<byte[]> apiKeyS = new ArrayList<>();
        for (int i = 0; i < bytes.length; ) {
            int size = Math.min(bytes.length - i, lengthAll);
            byte[] bytes1 = new byte[size];
            System.arraycopy(bytes, i, bytes1, 0, bytes1.length);
            apiKeyS.add(bytes1);
            i += bytes1.length;
        }

        for (int i = 0; i < apiKeyS.size(); i++) {
            byte[] bytes1 = apiKeyS.get(i);
            byte[] sendB = new byte[bytes1.length + 2];
            sendB[0] = ToothBrushWifiBleBy20Cmd.SET_API_KEY;
            sendB[1] = (byte) (i << 4);
            System.arraycopy(bytes1, 0, sendB, 2, bytes1.length);
            sendA7(sendB);
        }
    }

    public void getApiKey() {
        byte[] sendNext = new byte[2];
        sendNext[0] = ToothBrushWifiBleBy20Cmd.GET_API_KEY;
        sendA7(sendNext);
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
     * Initiate connection
     *
     * @return
     */
    public void setConnectWifi() {
        if (mWifiBleDeviceData != null) {
            mWifiBleDeviceData.setConnectWifi();
        }
    }

    /**
     * 扫描wifi
     * Scan wifi
     *
     * @return
     */
    public void scanWifi() {
        if (mWifiBleDeviceData != null) {
            mWifiBleDeviceData.getWifiList();
        }
    }

    /**
     * 获取wifi当前状态
     * Get the current status of Wi-Fi
     */
    public void getWifiCurrentState() {
        if (mWifiBleDeviceData != null) {
            mWifiBleDeviceData.getWifiCurrentState();
        }
    }

    /**
     * 获取到设备id
     * Get device id
     *
     * @return
     */
    public void getDeviceId() {
        if (mWifiBleDeviceData != null) {
            mWifiBleDeviceData.getDeviceId();
        }
    }

    /**
     * 当前连接wifi的名称
     * The name of the currently connected wifi
     *
     * @return
     */
    public void getConnectWifiName() {
        if (mWifiBleDeviceData != null) {
            mWifiBleDeviceData.getConnectWifiSsid();
        }
    }


    /**
     * 断开连接
     * Disconnect
     *
     * @return SendBleBean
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

    public void getServiceInfo(){
        if (mWifiBleDeviceData != null) {
            mWifiBleDeviceData.getServerInfo();
        }
    }


    /**
     * 发送A7指令
     *
     * @param bytes
     */
    public void sendA7(byte[] bytes) {
        SendMcuBean sendMcuBean = new SendMcuBean();
        sendMcuBean.setHex(mCid, bytes);
        sendData(sendMcuBean);
    }

    /**
     * 发送A6指令
     *
     * @param bytes
     */
    public void sendA6(byte[] bytes) {
        SendBleBean sendBleBean = new SendBleBean();
        sendBleBean.setHex(bytes);
        sendData(sendBleBean);
    }
}
