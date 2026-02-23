package br.com.casi.util;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;

public final class CsvUtil {
  private CsvUtil() {}

  public static List<CSVRecord> parse(InputStream in, Charset charset) throws IOException {
    try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, charset));
         CSVParser parser = CSVFormat.DEFAULT.builder()
                 .setHeader()
                 .setSkipHeaderRecord(true)
                 .setIgnoreEmptyLines(true)
                 .setTrim(true)
                 .setIgnoreSurroundingSpaces(true)     // ✅ Excel costuma pôr espaços nos campos
                 .setQuote('"')                        // ✅ garante parsing correto quando houver aspas
                 .setAllowMissingColumnNames(true)     // ✅ Aportes tem colunas sem nome
                 .build()
                 .parse(reader)) {

      List<CSVRecord> records = new ArrayList<>();
      for (CSVRecord r : parser) records.add(r);
      return records;
    }
  }

  public static String get(CSVRecord r, String header) {
    if (header == null) return null;
    if (!r.isMapped(header)) return null;

    String v = r.get(header);
    if (v == null) return null;

    // ✅ remove NBSP do Excel (aquele “espaço estranho”)
    v = v.replace('\u00A0', ' ').trim();

    return v.isBlank() ? null : v;
  }
}