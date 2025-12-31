package com.miapp.etl.utils;
import java.time.OffsetDateTime;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.ZoneId;
import java.time.ZonedDateTime;

public class DateNormalizer {

    private static final DateTimeFormatter TARGET_FORMAT = DateTimeFormatter.ISO_OFFSET_DATE_TIME;
    private static final ZoneId COLOMBIA_ZONE = ZoneId.of("America/Bogota");

    public static String normalize(String rawDate) {
        if (rawDate == null || rawDate.isEmpty()) return null;

        try {
            // 1. Intentar parsear como ISO con Offset (ej: 2025-12-23T14:28:55-05:00)
            return OffsetDateTime.parse(rawDate).format(TARGET_FORMAT);
        } catch (DateTimeParseException e1) {
            try {
                // 2. Intentar como LocalDateTime (sin offset) y asignarle Colombia
                LocalDateTime ldt = LocalDateTime.parse(rawDate);
                return ldt.atZone(COLOMBIA_ZONE).toOffsetDateTime().format(TARGET_FORMAT);
            } catch (DateTimeParseException e2) {
                try {
                    // 3. Formato común en algunos medios: "2025-12-23 08:10:50" (con espacio)
                    DateTimeFormatter altFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                    LocalDateTime ldt = LocalDateTime.parse(rawDate, altFormat);
                    return ldt.atZone(COLOMBIA_ZONE).toOffsetDateTime().format(TARGET_FORMAT);
                } catch (DateTimeParseException e3) {
                    // Si todo falla, devolver la original para no perder el dato, o loguear
                    return rawDate;
                }
            }
        }
    }
}