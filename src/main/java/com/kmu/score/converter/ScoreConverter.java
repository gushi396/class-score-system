package com.kmu.score.converter;

import org.apache.struts2.conversion.TypeConversionException;
import org.apache.struts2.util.StrutsTypeConverter;

import java.util.Map;

/**
 * 成绩类型转换器（Struts 2 类型转换）：把表单里的字符串转成 Double。
 *  - 去掉首尾空格，支持全角数字和全角小数点（例如输入法下打出的“８５．５”）
 *  - 最多一位小数；负数能转换成功，交给校验 XML 报“0~100”范围错误
 *  - 不是数字时抛 TypeConversionException，Struts 会显示 messages.properties 里的 invalid.fieldvalue.score
 * 在 ScoreForm-conversion.properties 中为 score 属性注册。
 */
public class ScoreConverter extends StrutsTypeConverter {

    @Override
    public Object convertFromString(Map context, String[] values, Class toClass) {
        if (values == null || values.length == 0 || values[0] == null) return null;
        StringBuilder sb = new StringBuilder();
        for (char ch : values[0].trim().toCharArray()) {
            if (ch >= '０' && ch <= '９') ch = (char) (ch - '０' + '0');
            else if (ch == '．') ch = '.';
            else if (ch == '－') ch = '-';
            sb.append(ch);
        }
        String s = sb.toString();
        if (s.isEmpty()) return null;
        if (!s.matches("-?\\d{1,3}(\\.\\d)?")) {
            throw new TypeConversionException("成绩格式不正确：" + values[0]);
        }
        return Double.valueOf(s);
    }

    @Override
    public String convertToString(Map context, Object o) {
        if (o == null) return "";
        double d = (Double) o;
        return d == Math.floor(d) ? String.valueOf((long) d) : String.valueOf(d);
    }
}
