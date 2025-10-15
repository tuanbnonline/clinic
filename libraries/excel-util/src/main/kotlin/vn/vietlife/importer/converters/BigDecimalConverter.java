package vn.vietlife.importer.converters;

import org.apache.commons.beanutils.ConversionException;
import org.apache.commons.beanutils.Converter;

import java.math.BigDecimal;

public class BigDecimalConverter implements Converter {

    @Override
    public Object convert(Class type, Object value) {
        if (value == null) return null;

        if (value instanceof String) {
            if (((String) value).isEmpty()) return null;
            String stringValue = (String) value;
            if (stringValue.length() > 18) {
                if (stringValue.contains("E")) {
                    String[] parts = stringValue.split("E");
                    String beforeE = parts[0];
                    String afterE = parts[1];
                    beforeE = beforeE.replaceAll("(?<=0)\\d", "0");
                    stringValue = beforeE + "E" + afterE;
                }
            }
            if (stringValue.split(",").length == 2) {
                stringValue = stringValue.replace(",", ".");
            }
            try {
                return new BigDecimal(stringValue);
            } catch (NumberFormatException e) {
                throw new ConversionException("Error converting from 'String' to 'BigDecimal' " + e.getMessage());
            }
        } else {
            throw new ConversionException("Unsupported conversion from " + value.getClass() + " to BigDecimal");
        }

    }
}
