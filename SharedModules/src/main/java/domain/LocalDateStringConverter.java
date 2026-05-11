package domain;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.time.LocalDate;

@Converter
public class LocalDateStringConverter implements AttributeConverter<LocalDate, String> {

    @Override
    public String convertToDatabaseColumn(LocalDate date) {
        if (date == null) return null;
        return date.toString(); // saves as "2000-03-15"
    }

    @Override
    public LocalDate convertToEntityAttribute(String value) {
        if (value == null) return null;
        return LocalDate.parse(value); // parses "2000-03-15" back to LocalDate
    }
}