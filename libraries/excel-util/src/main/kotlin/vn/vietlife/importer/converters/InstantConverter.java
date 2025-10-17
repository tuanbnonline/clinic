package vn.vietlife.importer.converters;


import org.apache.commons.beanutils.ConversionException;
import org.apache.commons.beanutils.Converter;
import org.apache.poi.ss.usermodel.DateUtil;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

public class InstantConverter implements Converter {
    @Override
    public Object convert(Class type, Object value) {
        if (value == null) return null;

        if (value instanceof String) {
            String stringValue = (String) value;
            try {
                double numericValue = Double.parseDouble(stringValue);
                return DateUtil.getJavaDate(numericValue, false).toInstant();
            } catch (NumberFormatException e) {
                List<DateTimeFormatter> formatters = Arrays.asList(
                        DateTimeFormatter.ofPattern("dd/MM/yyyy"),
                        DateTimeFormatter.ofPattern("d/M/yyyy"),
                        DateTimeFormatter.ofPattern("d/MM/yyyy"),
                        DateTimeFormatter.ofPattern("dd/M/yyyy"),
                        DateTimeFormatter.ofPattern("dd-MM-yyyy"),
                        DateTimeFormatter.ofPattern("d-M-yyyy"),
                        DateTimeFormatter.ofPattern("d-MM-yyyy"),
                        DateTimeFormatter.ofPattern("dd-M-yyyy")
                );
                for (DateTimeFormatter formatter : formatters) {
                    try {
                        LocalDate localDate = LocalDate.parse(stringValue, formatter);
                        LocalDateTime localDateTime = localDate.atStartOfDay();
                        return localDateTime.toInstant(ZoneOffset.UTC);
                    } catch (Exception ignored) {
                    }
                }
                throw new ConversionException("Error converting from 'String' to 'Instant' " + e.getMessage());
            }
        } else {
            throw new ConversionException("Unsupported conversion from " + value.getClass() + " to Instant");
        }
    }
}