package cn.net.aicare.modulelibrary.module.sphygmomanometer;

/**
 * xing<br>
 * 2019/5/11<br>
 * 额温枪指令
 */
public class SphyBleConfig {

    /**
     * 血压计(sphygmomanometer)
     *
     */
    public final static int BLOOD_PRESSURE =0x01;
    /**
     * 血压计wifi+ble
     */
    public final static int BLOOD_PRESSURE_WIFI_BLE =0x0038;

    /**
     * 稳定血压数据(Stabilize blood pressure data)
     */
    public static final byte SPHY = 0x01;
    /**
     * 实时血压数据(Real-time blood pressure data)
     */
    public static final byte SPHY_NOW = 0x02;
    /**
     * 设置单位(Set unit)
     */
    public static final byte SET_UNIT = (byte) 0x81;

    /**
     * 单位(mmhg)
     */
    public static final byte SPHY_UNIT_MMHG = (byte) 0x00;
    /**
     * 单位(kpa)
     */
    public static final byte SPHY_UNIT_KPA = (byte) 0x01;

    /**
     * 获取单位(Get units)
     */
    public static final byte GET_UNIT = (byte) 0x82;
    /**
     * 血压计互发指令(Sphygmomanometer exchange instructions)
     * 0：开始测量 Start measurement
     * 1：停止测试 Stop testing
     * 2：mcu开机 mcu boot
     * 3：mcu关机 mcu shutdown
     */
    public static final byte SHPY_CMD = (byte) 0x83;
    /**
     * 设置语音开关
     */
    public static final byte SET_SHPY_VOICE = (byte) 0x85;
    public static final byte GET_SHPY_VOICE = (byte) 0x86;
    /**
     * 开始测量(Start measurement)
     */
    public static final byte SHPY_CMD_START = (byte) 0x00;
    /**
     * 停止测量(Stop measuring)
     */
    public static final byte SHPY_CMD_STOP = (byte) 0x01;
    /**
     * 开机(Boot)
     */
    public static final byte SHPY_CMD_MCU_START = (byte) 0x02;
    /**
     * 关机(Shut down)
     */
    public static final byte SHPY_CMD_MCU_STOP = (byte) 0x03;


    /**
     * 错误信息(Error message)
     * 0：未找到高压(High voltage not found)
     * 1：无法正常加压，请检查是否插入袖带，或者重新插拔袖带气管
     * (Unable to pressurize normally, please check whether the cuff is inserted, or re-insert the cuff trachea)
     * 2：电量低(Low battery)
     * 3：传感器信号异常
     * 4：测量结果异常
     * 5：腕带过紧或气路堵塞
     * 6：测量中压力干扰严重
     * 7：压力超 290
     * 8：标定数据异常或存储 IC 异常
     *
     */
    public static final byte GET_ERR = (byte) 0xFF;

    /**
     * 获取离线记录
     */
    public static final byte SHPY_CMD_OFF_LINE_DATA_GET = (byte) 0x10;
    /**
     * 获取离线记录 - 所有
     */
    public static final byte SHPY_OFF_LINE_DATA_ALL = (byte) 0x01;
    /**
     * 获取离线记录 - 未同步
     */
    public static final byte SHPY_OFF_LINE_DATA_UN_SYNC = (byte) 0x02;
    /**
     * 获取离线记录 - 完成
     */
    public static final byte SHPY_OFF_LINE_DATA_COMPLETE = (byte) 0x03;
    /**
     * 获取离线记录 - 下一条
     */
    public static final byte SHPY_OFF_LINE_DATA_NEXT = (byte) 0x04;
    /**
     * 删除离线记录
     */
    public static final byte SHPY_OFF_LINE_DATA_DELETE = (byte) 0x05;

    /**
     * 离线记录状态返回
     */
    public static final byte SHPY_CMD_OFF_LINE_DATA_STATUS = (byte) 0x11;

    /**
     * 离线记录数据
     */
    public static final byte SHPY_CMD_OFF_LINE_DATA_RESULT = (byte) 0x12;

    /**
     * 无历史记录功能
     */
    public static final int OFF_LINE_STATUS_FUNCTION_OFF = 0xFF;
    /**
     * 无历史记录条数
     */
    public static final int OFF_LINE_STATUS_DATA_NULL = 0x00;
    /**
     * 有历史记录
     */
    public static final int OFF_LINE_STATUS_DATA_HAS = 0x01;
    /**
     * 历史记录发送完毕
     */
    public static final int OFF_LINE_STATUS_DATA_SYNC_COMPLETE = 0x02;


    /**
     * 设置类返回状态
     * 设置wifi的mac，密码 和设置的单位 和设置时间
     * 00 成功 01 失败 02 不支持
     * <p>
     * Set class return status
     * Set wifi mac, password, set unit and set time
     * 00 Success 01 Failure 02 Not supported
     */
    public final static int STATUS_SUCCESS = 0x00;
    public final static int STATUS_FAIL = 0x01;
    public final static int STATUS_NOT_SUPPORT = 0x02;


}
