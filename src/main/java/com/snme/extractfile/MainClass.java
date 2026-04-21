package com.snme.extractfile;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import javax.annotation.PostConstruct;

import org.dhatim.fastexcel.Workbook;
import org.dhatim.fastexcel.Worksheet;
import org.dhatim.fastexcel.reader.ReadableWorkbook;
import org.dhatim.fastexcel.reader.Row;
import org.dhatim.fastexcel.reader.Sheet;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.util.StopWatch;

@SpringBootApplication
@ComponentScan(basePackages = "com.snme")
public class MainClass {//test123

    private static final String INPUT_MAPPING_FILE = "C:\\Users\\a5131225\\Desktop\\1.xlsx";
    private static final String INPUT_SOURCE_FILE = "C:\\Users\\a5131225\\Desktop\\2.xlsx";
    private static final String OUTPUT_FILE = "C:\\Users\\a5131225\\Desktop\\3.xlsx";
    private static final String MATERIAL_APPROVER_FILE = "C:\\Users\\a5131225\\Desktop\\4.xlsx";

    private static final String LANGUAGE_INPUT_FILE =
            "C:\\Users\\a5131225\\Documents\\eclipse-workspace\\ExtractFile\\lang.txt";
    private static final String LANGUAGE_OUTPUT_FILE =
            "C:\\Users\\a5131225\\Documents\\eclipse-workspace\\ExtractFile\\lang2.txt";

    private static final int DEFAULT_OUTPUT_COLUMN_COUNT = 10;

    private int lastRowInserted = 1;
    private int indexOfLegacyCompany = 0; // column 1 = index 0

    // processing modes
    private boolean isGetLanguage = false;
    private boolean isGetUserGroup = false;
    private boolean isMappingMaterialGroup = false;

    private Workbook workbook;
    private Worksheet worksheet;

    private Map<String, List<String>> materialApprovers = new HashMap<>();

    public static void main(String[] args) {
        SpringApplication.run(MainClass.class, args);
    }

    @PostConstruct
    public void init() {
        if (isGetLanguage) {
            extractLanguageKeys();
            return;
        }

        try (OutputStream os = new FileOutputStream(OUTPUT_FILE)) {
            workbook = new Workbook(os, "DemoExcel", "1.0");
            worksheet = workbook.newWorksheet("Sheet 1");

            if (isMappingMaterialGroup) {
                loadMaterialApprovers();
            }

            if (isGetUserGroup) {
                generateUserGroupData();
            } else {
                processExcelMapping();
            }

            workbook.finish();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadMaterialApprovers() {
        try (ReadableWorkbook workbook = new ReadableWorkbook(new File(MATERIAL_APPROVER_FILE))) {
            Sheet sheet = workbook.getFirstSheet();

            sheet.openStream().forEach(row -> {
                String materialCode = getCellText(row, 0);
                String companyCode = getCellText(row, 1);

                if (!materialCode.isEmpty() && !companyCode.isEmpty()) {
                    String key = materialCode + "|" + companyCode;

                    List<String> approvers = Arrays.asList(
                            getOrDefaultValue(getCellText(row, 2)),
                            getOrDefaultValue(getCellText(row, 3)),
                            getOrDefaultValue(getCellText(row, 4)),
                            getOrDefaultValue(getCellText(row, 5)),
                            getOrDefaultValue(getCellText(row, 6))
                    );

                    materialApprovers.put(key, approvers);
                }
            });
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void generateUserGroupData() {
    	List<String> companies = Arrays.asList(
    	        "Company Alpha", "Company Beta", "Company Gamma",
    	        "Company Delta", "Company Epsilon", "Company Zeta",
    	        "Company Eta", "Company Theta", "Company Iota",
    	        "Company Kappa", "Company Lambda", "Company Mu",
    	        "Company Nu", "Company Xi", "Company Omicron",
    	        "Company Pi", "Company Rho", "Company Sigma",
    	        "Company Tau", "Company Upsilon", "Company Phi",
    	        "Company Chi", "Company Psi", "Company Omega",
    	        "Company A1", "Company B1", "Company C1",
    	        "Company D1", "Company E1", "Company F1",
    	        "Company G1", "Company H1", "Company I1",
    	        "Company J1", "Company K1", "Company L1"
    	);

    	List<String> companyCodes = Arrays.asList(
    	        "1001", "1002", "1003", "1004", "1008", "1010", "1015",
    	        "2001", "2002", "2003", "2004", "2005", "2006", "2007",
    	        "3001", "3002", "3003", "3004", "3005", "3006", "3007",
    	        "4001", "4002", "4003", "4004", "4005", "4006", "4007",
    	        "5001", "5002", "5003", "5004", "5005", "5006",
    	        "6001", "6002", "6003", "6004"
    	);

    	List<String> userGroupSuffixes = Arrays.asList(
    	        "OPS", "OPS Admin", "FIN", "FIN Admin", "PROC", "PROC Admin", "User"
    	);

        for (String company : companies) {
            for (String suffix : userGroupSuffixes) {
                System.out.println(company + " " + suffix);
            }
        }

        for (String companyCode : companyCodes) {
            for (int i = 0; i < userGroupSuffixes.size(); i++) {
                System.out.println(companyCode);
            }
        }
    }

    private void processExcelMapping() throws IOException {
        try (InputStream is = new FileInputStream(INPUT_MAPPING_FILE);
             ReadableWorkbook workbook = new ReadableWorkbook(is)) {

            StopWatch watch = new StopWatch();
            watch.start();

            workbook.getSheets().forEach(sheet -> {
                try (Stream<Row> rows = sheet.openStream()) {
                    Map<String, String> companyMapping = new HashMap<>();

                    rows.skip(1).forEach(row -> {
                        String s4CompanyCode = row.getCellRawValue(2).orElse(null);
                        String legacyCompanyCode = row.getCellRawValue(5).orElse(null);

                        if (s4CompanyCode != null) {
                            companyMapping.put(s4CompanyCode, legacyCompanyCode);
                        }
                    });

                    for (Map.Entry<String, String> entry : companyMapping.entrySet()) {
                        String s4CompanyCode = entry.getKey();
                        String legacyCompanyCode = entry.getValue();

                        if (s4CompanyCode != null) {
                            processSourceExcel(companyMapping, legacyCompanyCode, s4CompanyCode);
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });

            watch.stop();
        }
    }

    private void processSourceExcel(Map<String, String> companyMapping,
                                    String legacyCompanyCode,
                                    String s4CompanyCode) throws IOException {

        String correspondingLegacyCompany = companyMapping.get(s4CompanyCode);

        try (InputStream is = new FileInputStream(INPUT_SOURCE_FILE);
             ReadableWorkbook workbook = new ReadableWorkbook(is)) {

            StopWatch watch = new StopWatch();
            watch.start();

            workbook.getSheets().forEach(sheet -> {
                try (Stream<Row> rows = sheet.openStream()) {

                    List<String> matchingRows = new ArrayList<>();
                    Map<String, List<String>> mappedData = new HashMap<>();

                    rows.forEach(row -> {
                        String currentLegacyCompany =
                                row.getCellRawValue(indexOfLegacyCompany).orElse(null);

                        if (currentLegacyCompany != null
                                && currentLegacyCompany.equals(correspondingLegacyCompany)) {

                            StringBuilder tempRow = new StringBuilder();

                            for (int i = 0; i < DEFAULT_OUTPUT_COLUMN_COUNT; i++) {
                                tempRow.append(row.getCellRawValue(i).orElse(null)).append("|");
                            }

                            matchingRows.add(tempRow.toString());
                            mappedData.put(s4CompanyCode, matchingRows);
                        }
                    });

                    writeExcel(mappedData, legacyCompanyCode, s4CompanyCode);

                } catch (Exception e) {
                    e.printStackTrace();
                }
            });

            watch.stop();
        }
    }

    private void writeExcel(Map<String, List<String>> mappedData,
                            String legacyCompanyCode,
                            String s4CompanyCode) throws IOException {

        try {
            StopWatch watch = new StopWatch();
            watch.start();

            writeHeader();

            int currentRow = lastRowInserted;

            for (Map.Entry<String, List<String>> entry : mappedData.entrySet()) {
                List<String> rows = entry.getValue();

                for (String rowData : rows) {
                    String[] columns = rowData.split("\\|");

                    if (isMappingMaterialGroup) {
                        enrichMaterialApprovers(columns, s4CompanyCode);
                    }

                    for (int i = 0; i < columns.length; i++) {
                        int excelColumnIndex = i + 1;

                        if (indexOfLegacyCompany + 1 == excelColumnIndex) {
                            worksheet.value(currentRow, excelColumnIndex, s4CompanyCode);
                        } else {
                            worksheet.value(currentRow, excelColumnIndex, columns[i]);
                        }
                    }

                    currentRow++;
                }
            }

            lastRowInserted = currentRow;
            watch.stop();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void enrichMaterialApprovers(String[] columns, String s4CompanyCode) {
        if (columns.length < 2) {
            return;
        }

        String materialCode = columns[1];
        String approverKey = materialCode + "|" + s4CompanyCode;

        List<String> approvers = materialApprovers.get(approverKey);

        if (approvers != null && !approvers.isEmpty()) {
            int startIndex = 3; // write approvers starting from column index 3

            for (String approver : approvers) {
                if (startIndex < columns.length) {
                    columns[startIndex] = approver;
                    startIndex++;
                }

                if (approver != null) {
                    System.out.println("keyApprovers : " + approverKey + " : " + approver);
                }
            }
        }
    }

    private void writeHeader() {
        for (int i = 1; i <= DEFAULT_OUTPUT_COLUMN_COUNT; i++) {
            worksheet.value(0, i, "Column " + i);
        }
    }

    private void extractLanguageKeys() {
        Set<String> extractedStrings = new HashSet<>();

        String regex = "this\\.base\\.getMessage\\([\"']([^\"']+)[\"']\\)";
        Pattern pattern = Pattern.compile(regex);

        try (BufferedReader reader = new BufferedReader(new FileReader(LANGUAGE_INPUT_FILE))) {
            String line;

            while ((line = reader.readLine()) != null) {
                Matcher matcher = pattern.matcher(line);

                while (matcher.find()) {
                    extractedStrings.add(matcher.group(1));
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        try (PrintWriter writer = new PrintWriter(new FileWriter(LANGUAGE_OUTPUT_FILE))) {
            for (String value : extractedStrings) {
                writer.println(value);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private String getCellText(Row row, int columnIndex) {
        if (row.getCell(columnIndex) == null || row.getCell(columnIndex).getText() == null) {
            return "";
        }
        return row.getCell(columnIndex).getText();
    }

    private String getOrDefaultValue(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "NULL";
        }
        return value;
    }

    @SuppressWarnings("unused")
    private String getOrDefault(Map<String, String> map, String key, boolean isForFullName) {
        if (isForFullName) {
            if (key == null || key.trim().isEmpty()) {
                return "NULL";
            }
            if (map.containsKey(key)) {
                return map.get(key);
            }
            return "not exist : " + key;
        } else {
            if (key == null || key.trim().isEmpty()) {
                return "NULL";
            }
            if (map.containsKey(key)) {
                return key;
            }
            return "not exist : " + key;
        }
    }
}