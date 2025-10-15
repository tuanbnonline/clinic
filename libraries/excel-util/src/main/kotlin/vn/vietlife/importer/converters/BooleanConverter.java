package vn.vietlife.importer.converters;


import org.apache.commons.beanutils.ConversionException;
import org.apache.commons.beanutils.Converter;

import java.util.List;

public class BooleanConverter implements Converter {
    @Override
    public Object convert(Class type, Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof String) {
            try {
                List<String> trueStrings = List.of("Có");
                return trueStrings.contains(value.toString());
            } catch (Exception e) {
                throw new ConversionException("Failed to convert value to Boolean: " + value, e);
            }
        } else {
            throw new ConversionException("Unsupported conversion from " + value.getClass() + " to Boolean");
        }
    }
}