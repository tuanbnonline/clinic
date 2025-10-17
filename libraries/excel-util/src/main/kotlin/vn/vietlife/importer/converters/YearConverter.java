package vn.vietlife.importer.converters;


import org.apache.commons.beanutils.ConversionException;
import org.apache.commons.beanutils.Converter;

import java.time.Year;
import java.time.format.DateTimeParseException;

public class YearConverter implements Converter {
    @Override
    public Object convert(Class type, Object value) {
        if (value == null) return null;
        if (value instanceof String) {
            String stringValue = (String) value;
            try {
                return Year.parse(stringValue);
            } catch (DateTimeParseException e) {
                throw new ConversionException("Error converting from 'String' to 'Year' " + e.getMessage());
            }
        } else {
            throw new ConversionException("Unsupported conversion from " + value.getClass() + " to Year");
        }
    }
}
