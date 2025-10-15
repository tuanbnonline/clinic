package vn.vietlife.importer.converters;


import org.apache.commons.beanutils.ConversionException;
import org.apache.commons.beanutils.Converter;
import org.apache.poi.ss.usermodel.DateUtil;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

public class LocalDateTimeConverter implements Converter {
    @Override
    public Object convert(Class type, Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof String) {
            String stringValue = (String) value;
            try {
                double numericValue = Double.parseDouble(stringValue);
                Date date = DateUtil.getJavaDate(numericValue, false);
                return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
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
                        return localDate.atStartOfDay();
                    } catch (Exception ignored) {
                    }
                }
                throw new ConversionException("Failed to convert value to LocalDateTime: " + value);
            }
        } else {
            throw new ConversionException("Unsupported conversion from " + value.getClass() + " to LocalDateTime");
        }
    }
}