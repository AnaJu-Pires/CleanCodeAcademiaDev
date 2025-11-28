package br.com.academiadev.infrastructure.utils;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.lang.reflect.Field;
import java.util.List;

public class CsvExporter {

    public static <T> void exportToCsv(List<T> data, String fileName) {
        if (data == null || data.isEmpty()) {
            System.out.println("Nothing to export.");
            return;
        }

        Class<?> clazz = data.get(0).getClass();
        Field[] fields = clazz.getDeclaredFields();

        try (PrintWriter writer = new PrintWriter(new FileWriter(fileName))) {
            
            StringBuilder header = new StringBuilder();
            for (Field field : fields) {
                header.append(field.getName()).append(";");
            }

            writer.println(header.substring(0, header.length() - 1));

            for (T item : data) {
                StringBuilder row = new StringBuilder();
                for (Field field : fields) {
                    field.setAccessible(true); 
                    try {
                        Object value = field.get(item);
                        row.append(value != null ? value.toString() : "").append(";");
                    } catch (IllegalAccessException e) {
                        row.append("Error;");
                    }
                }
                writer.println(row.substring(0, row.length() - 1));
            }

            System.out.println("File exported successfully: " + fileName);

        } catch (IOException e) {
            System.out.println("Error writing CSV: " + e.getMessage());
        }
    }
}