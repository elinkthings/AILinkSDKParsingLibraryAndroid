package cn.net.aicare.modulelibrary.module.EightDoubleBodyfatScale;

/**
 * 双频八电极体脂秤体脂数据
 *
 * @author xing
 * @date 2024/06/11
 */
public class EightDoubleMcuBodyFatBean {

    /**
     * 是否需要补全数据
     */
    private boolean addData;

    /**
     * 身体质量指数,精度 0.1
     */
    private double bmi;

    /**
     * 全身体脂率,精度 0.1%
     */
    private double bodyBfr;

    /**
     * 全身肌肉率,精度 0.1%
     */
    private double bodyRom;

    /**
     * 左上肢脂肪量,精度 0.1kg
     */
    private double leftUpperFatMass;

    /**
     * 右上肢脂肪量,精度 0.1kg
     */
    private double rightUpperFatMass;

    /**
     * 躯干脂肪量,精度 0.1kg
     */
    private double bodyFatMass;

    /**
     * 左下肢脂肪量,精度 0.1kg
     */
    private double leftLowerFatMass;

    /**
     * 右下肢脂肪量,精度 0.1kg
     */
    private double rightLowerFatMass;

    /**
     * 左上肢肌肉量,精度 0.1kg
     */
    private double leftUpperMuscleMass;

    /**
     * 右上肢肌肉量,精度 0.1kg
     */
    private double rightUpperMuscleMass;


    /**
     * 躯干肌肉量,精度 0.1kg
     */
    private double bodyMuscleMass;

    /**
     * 左下肢肌肉量,精度 0.1kg
     */
    private double leftLowerMuscleMass;

    /**
     * 右下肢肌肉量,精度 0.1kg
     */
    private double rightLowerMuscleMass;

    /**
     * 身体水分,精度 0.1%
     */
    private double bodyWater;


    /**
     * 骨重量,精度 0.1kg
     */
    private double bm;


    /**
     * 基础代谢率,精度 1kcal
     */
    private int bmr;

    /**
     * 蛋白率,精度 0.1%
     */
    private double pp;

    /**
     * 内脏脂肪指数,精度 1
     */
    private int uvi;

    /**
     * 皮下脂肪率,精度 0.1%
     */
    private double sfr;

    /**
     * 身高,单位 cm
     */
    private int height;

    /**
     * 身体年龄,单位 1岁
     */
    private int bodyAge;

    /**
     * 脂肪量,精度 0.1kg
     */
    private double fatMass;
    /**
     * 体内水分,精度 0.1kg
     */
    private double waterMass;
    /**
     * 骨盐量,精度 0.1kg
     */
    private double boneSalt;
    /**
     * 无机盐,精度 0.1kg
     */
    private double minerals;
    /**
     * 蛋白质量
     */
    private double proteinMass;
    /**
     * 肌肉量,精度 0.1kg
     */
    private double muscleMass;
    /**
     * 去脂体重,精度 0.1kg
     */
    private double weightWithoutFat;
    /**
     * 骨骼肌,精度 0.1kg
     */
    private double skeletalMuscleMass;
    /**
     * 身体得分
     */
    private int bodyScore;
    /**
     * 标准体重
     */
    private double standardWeight;
    /**
     * 肌肉控制
     */
    private double muscleControl;
    /**
     * 腰臀比,精度 0.1
     */
    private double waistHipRatio;
    /**
     * 体型控制
     */
    private double bodyTypeControl;
    /**
     * 体重控制
     */
    private double weightControl;
    /**
     * 脂肪控制
     */
    private double fatControl;
    /**
     * 左上肢脂肪占比,精度 0.1%
     */
    private double leftUpperFatRate;
    /**
     * 右上肢脂肪占比,精度 0.1%
     */
    private double rightUpperFatRate;
    /**
     * 躯干脂肪占比,精度 0.1%
     */
    private double bodyFatRate;
    /**
     * 左下肢脂肪占比,精度 0.1%
     */
    private double leftLowerFatRate;
    /**
     * 右下肢脂肪占比,精度 0.1%
     */
    private double rightLowerFatRate;
    /**
     * 左上肢肌肉占比,精度 0.1%
     */
    private double leftUpperMuscleRate;
    /**
     * 右上肢肌肉占比,精度 0.1%
     */
    private double rightUpperMuscleRate;
    /**
     * 躯干肌肉占比,精度 0.1%
     */
    private double bodyMuscleRate;
    /**
     * 左下肢肌肉占比,精度 0.1%
     */
    private double leftLowerMuscleRate;
    /**
     * 右下肢肌肉占比,精度 0.1%
     */
    private double rightLowerMuscleRate;

    public EightDoubleMcuBodyFatBean() {
    }

    public boolean isAddData() {
        return addData;
    }

    public void setAddData(boolean addData) {
        this.addData = addData;
    }

    public double getBmi() {
        return bmi;
    }

    public void setBmi(double bmi) {
        this.bmi = bmi;
    }

    public double getBodyBfr() {
        return bodyBfr;
    }

    public void setBodyBfr(double bodyBfr) {
        this.bodyBfr = bodyBfr;
    }

    public double getBodyRom() {
        return bodyRom;
    }

    public void setBodyRom(double bodyRom) {
        this.bodyRom = bodyRom;
    }

    public double getLeftUpperFatMass() {
        return leftUpperFatMass;
    }

    public void setLeftUpperFatMass(double leftUpperFatMass) {
        this.leftUpperFatMass = leftUpperFatMass;
    }

    public double getRightUpperFatMass() {
        return rightUpperFatMass;
    }

    public void setRightUpperFatMass(double rightUpperFatMass) {
        this.rightUpperFatMass = rightUpperFatMass;
    }

    public double getBodyFatMass() {
        return bodyFatMass;
    }

    public void setBodyFatMass(double bodyFatMass) {
        this.bodyFatMass = bodyFatMass;
    }

    public double getLeftLowerFatMass() {
        return leftLowerFatMass;
    }

    public void setLeftLowerFatMass(double leftLowerFatMass) {
        this.leftLowerFatMass = leftLowerFatMass;
    }

    public double getRightLowerFatMass() {
        return rightLowerFatMass;
    }

    public void setRightLowerFatMass(double rightLowerFatMass) {
        this.rightLowerFatMass = rightLowerFatMass;
    }

    public double getLeftUpperMuscleMass() {
        return leftUpperMuscleMass;
    }

    public void setLeftUpperMuscleMass(double leftUpperMuscleMass) {
        this.leftUpperMuscleMass = leftUpperMuscleMass;
    }

    public double getRightUpperMuscleMass() {
        return rightUpperMuscleMass;
    }

    public void setRightUpperMuscleMass(double rightUpperMuscleMass) {
        this.rightUpperMuscleMass = rightUpperMuscleMass;
    }

    public double getBodyMuscleMass() {
        return bodyMuscleMass;
    }

    public void setBodyMuscleMass(double bodyMuscleMass) {
        this.bodyMuscleMass = bodyMuscleMass;
    }

    public double getLeftLowerMuscleMass() {
        return leftLowerMuscleMass;
    }

    public void setLeftLowerMuscleMass(double leftLowerMuscleMass) {
        this.leftLowerMuscleMass = leftLowerMuscleMass;
    }

    public double getRightLowerMuscleMass() {
        return rightLowerMuscleMass;
    }

    public void setRightLowerMuscleMass(double rightLowerMuscleMass) {
        this.rightLowerMuscleMass = rightLowerMuscleMass;
    }

    public double getBodyWater() {
        return bodyWater;
    }

    public void setBodyWater(double bodyWater) {
        this.bodyWater = bodyWater;
    }

    public double getBm() {
        return bm;
    }

    public void setBm(double bm) {
        this.bm = bm;
    }

    public int getBmr() {
        return bmr;
    }

    public void setBmr(int bmr) {
        this.bmr = bmr;
    }

    public double getPp() {
        return pp;
    }

    public void setPp(double pp) {
        this.pp = pp;
    }

    public int getUvi() {
        return uvi;
    }

    public void setUvi(int uvi) {
        this.uvi = uvi;
    }

    public double getSfr() {
        return sfr;
    }

    public void setSfr(double sfr) {
        this.sfr = sfr;
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public int getBodyAge() {
        return bodyAge;
    }

    public void setBodyAge(int bodyAge) {
        this.bodyAge = bodyAge;
    }

    public double getFatMass() {
        return fatMass;
    }

    public void setFatMass(double fatMass) {
        this.fatMass = fatMass;
    }

    public double getWaterMass() {
        return waterMass;
    }

    public void setWaterMass(double waterMass) {
        this.waterMass = waterMass;
    }

    public double getBoneSalt() {
        return boneSalt;
    }

    public void setBoneSalt(double boneSalt) {
        this.boneSalt = boneSalt;
    }

    public double getMinerals() {
        return minerals;
    }

    public void setMinerals(double minerals) {
        this.minerals = minerals;
    }

    public double getProteinMass() {
        return proteinMass;
    }

    public void setProteinMass(double proteinMass) {
        this.proteinMass = proteinMass;
    }

    public double getMuscleMass() {
        return muscleMass;
    }

    public void setMuscleMass(double muscleMass) {
        this.muscleMass = muscleMass;
    }

    public double getWeightWithoutFat() {
        return weightWithoutFat;
    }

    public void setWeightWithoutFat(double weightWithoutFat) {
        this.weightWithoutFat = weightWithoutFat;
    }

    public double getSkeletalMuscleMass() {
        return skeletalMuscleMass;
    }

    public void setSkeletalMuscleMass(double skeletalMuscleMass) {
        this.skeletalMuscleMass = skeletalMuscleMass;
    }

    public int getBodyScore() {
        return bodyScore;
    }

    public void setBodyScore(int bodyScore) {
        this.bodyScore = bodyScore;
    }

    public double getStandardWeight() {
        return standardWeight;
    }

    public void setStandardWeight(double standardWeight) {
        this.standardWeight = standardWeight;
    }

    public double getMuscleControl() {
        return muscleControl;
    }

    public void setMuscleControl(double muscleControl) {
        this.muscleControl = muscleControl;
    }

    public double getWaistHipRatio() {
        return waistHipRatio;
    }

    public void setWaistHipRatio(double waistHipRatio) {
        this.waistHipRatio = waistHipRatio;
    }

    public double getBodyTypeControl() {
        return bodyTypeControl;
    }

    public void setBodyTypeControl(double bodyTypeControl) {
        this.bodyTypeControl = bodyTypeControl;
    }

    public double getWeightControl() {
        return weightControl;
    }

    public void setWeightControl(double weightControl) {
        this.weightControl = weightControl;
    }

    public double getFatControl() {
        return fatControl;
    }

    public void setFatControl(double fatControl) {
        this.fatControl = fatControl;
    }

    public double getLeftUpperFatRate() {
        return leftUpperFatRate;
    }

    public void setLeftUpperFatRate(double leftUpperFatRate) {
        this.leftUpperFatRate = leftUpperFatRate;
    }

    public double getRightUpperFatRate() {
        return rightUpperFatRate;
    }

    public void setRightUpperFatRate(double rightUpperFatRate) {
        this.rightUpperFatRate = rightUpperFatRate;
    }

    public double getBodyFatRate() {
        return bodyFatRate;
    }

    public void setBodyFatRate(double bodyFatRate) {
        this.bodyFatRate = bodyFatRate;
    }

    public double getLeftLowerFatRate() {
        return leftLowerFatRate;
    }

    public void setLeftLowerFatRate(double leftLowerFatRate) {
        this.leftLowerFatRate = leftLowerFatRate;
    }

    public double getRightLowerFatRate() {
        return rightLowerFatRate;
    }

    public void setRightLowerFatRate(double rightLowerFatRate) {
        this.rightLowerFatRate = rightLowerFatRate;
    }

    public double getLeftUpperMuscleRate() {
        return leftUpperMuscleRate;
    }

    public void setLeftUpperMuscleRate(double leftUpperMuscleRate) {
        this.leftUpperMuscleRate = leftUpperMuscleRate;
    }

    public double getRightUpperMuscleRate() {
        return rightUpperMuscleRate;
    }

    public void setRightUpperMuscleRate(double rightUpperMuscleRate) {
        this.rightUpperMuscleRate = rightUpperMuscleRate;
    }

    public double getBodyMuscleRate() {
        return bodyMuscleRate;
    }

    public void setBodyMuscleRate(double bodyMuscleRate) {
        this.bodyMuscleRate = bodyMuscleRate;
    }

    public double getLeftLowerMuscleRate() {
        return leftLowerMuscleRate;
    }

    public void setLeftLowerMuscleRate(double leftLowerMuscleRate) {
        this.leftLowerMuscleRate = leftLowerMuscleRate;
    }

    public double getRightLowerMuscleRate() {
        return rightLowerMuscleRate;
    }

    public void setRightLowerMuscleRate(double rightLowerMuscleRate) {
        this.rightLowerMuscleRate = rightLowerMuscleRate;
    }

    /**
     * 复制
     *
     * @return {@link EightDoubleMcuBodyFatBean}
     */
    public EightDoubleMcuBodyFatBean copy() {
        EightDoubleMcuBodyFatBean bean = new EightDoubleMcuBodyFatBean();
        bean.setAddData(this.addData);
        bean.setBmi(this.bmi);
        bean.setBodyBfr(this.bodyBfr);
        bean.setBodyRom(this.bodyRom);
        bean.setLeftUpperFatMass(this.leftUpperFatMass);
        bean.setRightUpperFatMass(this.rightUpperFatMass);
        bean.setBodyFatMass(this.bodyFatMass);
        bean.setLeftLowerFatMass(this.leftLowerFatMass);
        bean.setRightLowerFatMass(this.rightLowerFatMass);
        bean.setLeftUpperMuscleMass(this.leftUpperMuscleMass);
        bean.setRightUpperMuscleMass(this.rightUpperMuscleMass);
        bean.setBodyMuscleMass(this.bodyMuscleMass);
        bean.setLeftLowerMuscleMass(this.leftLowerMuscleMass);
        bean.setRightLowerMuscleMass(this.rightLowerMuscleMass);
        bean.setBodyWater(this.bodyWater);
        bean.setBm(this.bm);
        bean.setBmr(this.bmr);
        bean.setPp(this.pp);
        bean.setUvi(this.uvi);
        bean.setSfr(this.sfr);
        bean.setHeight(this.height);
        bean.setBodyAge(this.bodyAge);
        bean.setFatMass(this.fatMass);
        bean.setWaterMass(this.waterMass);
        bean.setBoneSalt(this.boneSalt);
        bean.setMinerals(this.minerals);
        bean.setProteinMass(this.proteinMass);
        bean.setMuscleMass(this.muscleMass);
        bean.setWeightWithoutFat(this.weightWithoutFat);
        bean.setSkeletalMuscleMass(this.skeletalMuscleMass);
        bean.setBodyScore(this.bodyScore);
        bean.setStandardWeight(this.standardWeight);
        bean.setMuscleControl(this.muscleControl);
        bean.setWaistHipRatio(this.waistHipRatio);
        bean.setBodyTypeControl(this.bodyTypeControl);
        bean.setWeightControl(this.weightControl);
        bean.setFatControl(this.fatControl);
        bean.setLeftUpperFatRate(this.leftUpperFatRate);
        bean.setRightUpperFatRate(this.rightUpperFatRate);
        bean.setBodyFatRate(this.bodyFatRate);
        bean.setLeftLowerFatRate(this.leftLowerFatRate);
        bean.setRightLowerFatRate(this.rightLowerFatRate);
        bean.setLeftUpperMuscleRate(this.leftUpperMuscleRate);
        bean.setRightUpperMuscleRate(this.rightUpperMuscleRate);
        bean.setBodyMuscleRate(this.bodyMuscleRate);
        bean.setLeftLowerMuscleRate(this.leftLowerMuscleRate);
        bean.setRightLowerMuscleRate(this.rightLowerMuscleRate);
        return bean;
    }


    @Override
    public String toString() {
        return "EightDoubleMcuBodyFatBean{" +
                "addData=" + addData +
                "bmi=" + bmi +
                ", bodyBfr=" + bodyBfr +
                ", bodyRom=" + bodyRom +
                ", leftUpperFatMass=" + leftUpperFatMass +
                ", rightUpperFatMass=" + rightUpperFatMass +
                ", bodyFatMass=" + bodyFatMass +
                ", leftLowerFatMass=" + leftLowerFatMass +
                ", rightLowerFatMass=" + rightLowerFatMass +
                ", leftUpperMuscleMass=" + leftUpperMuscleMass +
                ", rightUpperMuscleMass=" + rightUpperMuscleMass +
                ", bodyMuscleMass=" + bodyMuscleMass +
                ", leftLowerMuscleMass=" + leftLowerMuscleMass +
                ", rightLowerMuscleMass=" + rightLowerMuscleMass +
                ", bodyWater=" + bodyWater +
                ", bm=" + bm +
                ", bmr=" + bmr +
                ", pp=" + pp +
                ", uvi=" + uvi +
                ", sfr=" + sfr +
                ", height=" + height +
                ", bodyAge=" + bodyAge +
                ", fatMass=" + fatMass +
                ", waterMass=" + waterMass +
                ", boneSalt=" + boneSalt +
                ", minerals=" + minerals +
                ", proteinMass=" + proteinMass +
                ", muscleMass=" + muscleMass +
                ", weightWithoutFat=" + weightWithoutFat +
                ", skeletalMuscleMass=" + skeletalMuscleMass +
                ", bodyScore=" + bodyScore +
                ", standardWeight=" + standardWeight +
                ", muscleControl=" + muscleControl +
                ", waistHipRatio=" + waistHipRatio +
                ", bodyTypeControl=" + bodyTypeControl +
                ", weightControl=" + weightControl +
                ", fatControl=" + fatControl +
                ", leftUpperFatRate=" + leftUpperFatRate +
                ", rightUpperFatRate=" + rightUpperFatRate +
                ", bodyFatRate=" + bodyFatRate +
                ", leftLowerFatRate=" + leftLowerFatRate +
                ", rightLowerFatRate=" + rightLowerFatRate +
                ", leftUpperMuscleRate=" + leftUpperMuscleRate +
                ", rightUpperMuscleRate=" + rightUpperMuscleRate +
                ", bodyMuscleRate=" + bodyMuscleRate +
                ", leftLowerMuscleRate=" + leftLowerMuscleRate +
                ", rightLowerMuscleRate=" + rightLowerMuscleRate +
                '}';
    }

    /**
     * 中文打印
     */
    public String toChineseString() {
        return "EightDoubleMcuBodyFatBean{" +
                "是否需要补全数据=" + addData +
                ", BMI=" + bmi +
                ", 全身体脂率=" + bodyBfr +
                ", 全身肌肉率=" + bodyRom +
                ", 左上肢脂肪量=" + leftUpperFatMass +
                ", 右上肢脂肪量=" + rightUpperFatMass +
                ", 躯干脂肪量=" + bodyFatMass +
                ", 左下肢脂肪量=" + leftLowerFatMass +
                ", 右下肢脂肪量=" + rightLowerFatMass +
                ", 左上肢肌肉量=" + leftUpperMuscleMass +
                ", 右上肢肌肉量=" + rightUpperMuscleMass +
                ", 躯干肌肉量=" + bodyMuscleMass +
                ", 左下肢肌肉量=" + leftLowerMuscleMass +
                ", 右下肢肌肉量=" + rightLowerMuscleMass +
                ", 身体水分=" + bodyWater +
                ", 骨重量=" + bm +
                ", 基础代谢率=" + bmr +
                ", 蛋白率=" + pp +
                ", 内脏脂肪指数=" + uvi +
                ", 皮下脂肪率=" + sfr +
                ", 身高=" + height +
                ", 身体年龄=" + bodyAge +
                ", 脂肪量=" + fatMass +
                ", 体内水分=" + waterMass +
                ", 骨盐量=" + boneSalt +
                ", 无机盐=" + minerals +
                ", 蛋白质量=" + proteinMass +
                ", 肌肉量=" + muscleMass +
                ", 去脂体重=" + weightWithoutFat +
                ", 骨骼肌=" + skeletalMuscleMass +
                ", 身体得分=" + bodyScore +
                ", 标准体重=" + standardWeight +
                ", 肌肉控制=" + muscleControl +
                ", 腰臀比=" + waistHipRatio +
                ", 体型控制=" + bodyTypeControl +
                ", 体重控制=" + weightControl +
                ", 脂肪控制=" + fatControl +
                ", 左上肢脂肪占比=" + leftUpperFatRate +
                ", 右上肢脂肪占比=" + rightUpperFatRate +
                ", 躯干脂肪占比=" + bodyFatRate +
                ", 左下肢脂肪占比=" + leftLowerFatRate +
                ", 右下肢脂肪占比=" + rightLowerFatRate +
                ", 左上肢肌肉占比=" + leftUpperMuscleRate +
                ", 右上肢肌肉占比=" + rightUpperMuscleRate +
                ", 躯干肌肉占比=" + bodyMuscleRate +
                ", 左下肢肌肉占比=" + leftLowerMuscleRate +
                ", 右下肢肌肉占比=" + rightLowerMuscleRate +
                '}';
    }
}
