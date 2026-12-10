package cn.net.aicare.modulelibrary.module.ToothBrush;

/**
 * 牙刷ble cmd
 *
 * @author xing
 * @date 2026/10/28
 */
public class ToothBrushBleCmd {

    //===================================A6=================================

    /**
     * 获取牙刷支持的档位 0x36
     * Get the gear supported by the toothbrush
     */
    public final static int GET_TOOTHBRUSH_GEARS=0x36;


    /**
     *请求授权 0x7F
     * Request authorization
     */
    public final static int REQUEST_TOKEN=0x7F;

    /**
     * 牙刷请求专用指令 0xC0
     */
    public final static int REQUEST_CODE = 0xC0;

    //===================================A7=================================
    /**
     * 设置默认刷牙时长和工作档位 0x02
     * Set the default brushing time and working gear
     */
    public final static int SET_TOOTHBRUSH_TIME_GEARS = 0x02;


    /**
     * 获取默认刷牙时长和工作档位 0x03
     * Get the default brushing time and working gear
     */
    public final static int GET_TOOTHBRUSH_TIME_GEARS = 0x03;


    /**
     * APP 试用指令 0x06
     *APP trial instruction
     */

    public final static int THE_TRIAL_ORDER = 0x06;


    /**
     * MCU 上报当前工作档位和工作阶段 0x07
     * MCU reports the current working gear and working stage
     */
    public final static int REPORT_CURRENT_GEARS = 0x07;


    /**
     * APP 设置手动设置（自定义）档位 0x09
     *APP set manual setting (custom) gear
     */

    public final static int SET_MANUAL_MODE = 0x09;

    /**
     * APP 获取手动设置（自定义）档位 0x0A
     * APP get manual setting (custom) gear
     */
    public final static int GET_MANUAL_MODE = 0x0A;


    /**
     * APP 启动/关闭牙刷 0x0B
     * APP turn on/off toothbrush
     */
    public final static int START_CLOSE_TOOTHBRUSH =0x0B;

    /**
     * APP 设置二级档位默认值 0x0C
     * APP sets the default value of the second gear
     */
    public final static int SET_SECOND_GEARS =0x0C;


    /**
     *APP 获取二级档位默认值 0x0D
     * APP gets the default value of the second gear
     */
    public  final static int GET_SECOND_GEARS =0x0D;

    /**
     * APP设置播报语音（语言） 0x0E
     * 0x00：中文；0x02：英文
     */
    public final static int DEVICE_LANGUAGE = 0x0E;

    /**
     * 旅行锁 开关 0x0F
     */
    public  final static int TRAVEL_LOCK =0x0F;

    /**
     * APP查询指定模式档位信息 0x10
     */
    public  final static int GET_MODE_GEAR_INFO =0x10;

    /**
     * 防飞溅模式 开关 0x11
     */
    public final static int ANTI_SPLASH_MODE = 0x11;

    /**
     * 四区数据上报格式 0x12
     * 参考六区：档位、实际时长、分区时长、电量、默认时长
     * 9-10 上颚右边；11-12 下颚右边；13-14 上颚左边；15-16 下颚左边（大端序，1-based）
     */
    public final static int UPDATE_FOUR_RESULT_DATA = 0x12;

    /**
     * 六区数据上报格式 0xFA
     * mode、workTime、上中/下中/上右/下右/上左/下左、电量、默认时长（大端序）
     */
    public final static int UPDATE_SIX_RESULT_DATA = 0xFA;

    /**
     * 十六面数据上报格式 0xFB
     * mode、workTime、16 个分区时长、电量、默认时长（大端序）
     */
    public final static int UPDATE_SIXTEEN_RESULT_DATA = 0xFB;

    /**
     * app 获取刷牙最终结果 0xFD
     * app gets the final result of brushing
     */
    public final static int BRUSH_TEETH_TO_COMPLETE =0xFD;

    /**
     * 设备支持的功能 0x80
     */
    public final static int GET_SUPPORTED_FEATURES =0x80;

    /**
     * 刷牙工作状态 0xFC
     */
    public final static int REPORT_CURRENT_GEARS_BLE=0xFC;

    /**
     * APP 下发数据上报完成 0xFE
     * APP issued data report completed
     */
    public  final static int ISSUE_DATA_REPORT_COMPLETED =0xFE;



    /**
     *     0：没有授权
     *     0: No authorization
     */
    public final static int NO_TOKEN=0;
    /**
     * 1：已经授权
     * 1: Authorized
     */
    public final static int HAS_TOKEN=1;
    /**
     * 2：不需要授权
     * 2: No authorization required
     */
    public final static int WITHOUT_TOKEN=2;
    /**
     * 3：授权成功
     * 3: Authorization is successful
     */
    public final static int SUCCESS_TOKEN =3;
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
    public final static int STATUS_NOSUPORT = 0x02;

//-----------历史记录================


    /**
     * APP获取离线历史记录条数
     */
    public final static int REQUEST_OFFLINE_HISTORY_NUM = 0x11;

    /**
     * APP请求接收离线历史记录
     */
    public final static int REQUEST_RECEIVE_OFFLINE_HISTORY = 0x12;

    /**
     * APP请求取消接收离线历史记录
     */
    public final static int REQUEST_CANCEL_OFFLINE_HISTORY = 0x13;

    /**
     * APP请求清空离线历史记录
     */
    public final static int REQUEST_CLEAR_OFFLINE_HISTORY = 0x14;

    /**
     * MCU发送离线历史记录
     */
    public final static int MCU_SEND_OFFLINE_HISTORY = 0x15;

    /**
     *
     */
    public final static int MCU_SEND_OFFLINE_HISTORY_STATE = 0x16;





}
