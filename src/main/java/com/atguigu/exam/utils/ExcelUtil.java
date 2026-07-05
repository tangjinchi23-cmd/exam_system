package com.atguigu.exam.utils;

import com.atguigu.exam.vo.QuestionImportVo;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Excel file processing utility class
 * Used to parse the Excel file for question import
 */
public class ExcelUtil {

    /**
     * Parse the Excel file and convert it into a list of question import DTOs
     *
     * Excel format requirements:
     * The first row is the header row: Question Content|Question Type|Is Multiple Choice|Category ID|Difficulty|Score|Option A|Option B|Option C|Option D|Correct Answer|Analysis
     *
     * @param file the Excel file
     * @return the list of question import DTOs
     * @throws IOException a file read exception
     */
    public static List<QuestionImportVo> parseExcel(MultipartFile file) throws IOException {
        List<QuestionImportVo> questions = new ArrayList<>();

        // Get the file input stream
        InputStream inputStream = file.getInputStream();
        Workbook workbook = null;

        try {
            // Choose the corresponding workbook type based on the file extension
            String fileName = file.getOriginalFilename();
            if (fileName != null && fileName.endsWith(".xlsx")) {
                workbook = new XSSFWorkbook(inputStream); // Excel 2007+
            } else {
                workbook = new HSSFWorkbook(inputStream); // Excel 97-2003
            }

            // Get the first sheet
            Sheet sheet = workbook.getSheetAt(0);

            // Read data starting from the second row (the first row is the header)
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                QuestionImportVo question = new QuestionImportVo();

                // Read the basic information
                question.setTitle(getCellValue(row.getCell(0))); // Question content
                question.setType(getCellValue(row.getCell(1))); // Question type
                question.setMulti("Yes".equalsIgnoreCase(getCellValue(row.getCell(2))) || "true".equalsIgnoreCase(getCellValue(row.getCell(2)))); // Is multiple choice

                // Category ID
                String categoryIdStr = getCellValue(row.getCell(3));
                if (categoryIdStr != null && !categoryIdStr.isEmpty()) {
                    try {
                        question.setCategoryId(Long.parseLong(categoryIdStr));
                    } catch (NumberFormatException e) {
                        question.setCategoryId(1L); // Default category
                    }
                }

                question.setDifficulty(getCellValue(row.getCell(4))); // Difficulty

                // Score
                String scoreStr = getCellValue(row.getCell(5));
                if (scoreStr != null && !scoreStr.isEmpty()) {
                    try {
                        question.setScore(Integer.parseInt(scoreStr));
                    } catch (NumberFormatException e) {
                        question.setScore(5); // Default score
                    }
                }

                // Handle multiple choice options
                if ("CHOICE".equals(question.getType())) {
                    List<QuestionImportVo.ChoiceImportDto> choices = new ArrayList<>();
                    String correctAnswer = getCellValue(row.getCell(10)); // Correct answer column

                    // Read options A-D
                    for (int j = 0; j < 4; j++) {
                        String optionContent = getCellValue(row.getCell(6 + j));
                        if (optionContent != null && !optionContent.trim().isEmpty()) {
                            QuestionImportVo.ChoiceImportDto choice = new QuestionImportVo.ChoiceImportDto();
                            choice.setContent(optionContent);
                            choice.setSort(j + 1);

                            // Determine whether it is a correct answer
                            char optionLabel = (char) ('A' + j);
                            boolean isCorrect = correctAnswer != null && correctAnswer.contains(String.valueOf(optionLabel));
                            choice.setIsCorrect(isCorrect);

                            choices.add(choice);
                        }
                    }
                    question.setChoices(choices);
                } else {
                    // For true/false and short answer questions, set the answer directly
                    question.setAnswer(getCellValue(row.getCell(10)));
                }

                question.setAnalysis(getCellValue(row.getCell(11))); // Analysis

                // Validate the required fields
                if (question.getTitle() != null && !question.getTitle().trim().isEmpty() &&
                    question.getType() != null && !question.getType().trim().isEmpty()) {
                    questions.add(question);
                }
            }

        } finally {
            if (workbook != null) {
                workbook.close();
            }
            inputStream.close();
        }

        return questions;
    }

    /**
     * Get the string value of a cell
     * @param cell the cell
     * @return the string value
     */
    private static String getCellValue(Cell cell) {
        if (cell == null) {
            return null;
        }

        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                // If it is a number, convert it to a string
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                } else {
                    return String.valueOf((long) cell.getNumericCellValue());
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            default:
                return null;
        }
    }

    /**
     * Generate the byte array of the Excel template file
     * @return the byte array of the Excel template file
     */
    public static byte[] generateTemplate() throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Question Import Template");

        // Create the header row
        Row headerRow = sheet.createRow(0);
        String[] headers = {
            "Question Content", "Question Type", "Is Multiple Choice", "Category ID", "Difficulty", "Score",
            "Option A", "Option B", "Option C", "Option D", "Correct Answer", "Analysis"
        };

        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
        }

        // Create an example data row
        Row exampleRow = sheet.createRow(1);
        exampleRow.createCell(0).setCellValue("Which of the following is a core feature of the Spring framework?");
        exampleRow.createCell(1).setCellValue("CHOICE");
        exampleRow.createCell(2).setCellValue("No");
        exampleRow.createCell(3).setCellValue("1");
        exampleRow.createCell(4).setCellValue("MEDIUM");
        exampleRow.createCell(5).setCellValue("5");
        exampleRow.createCell(6).setCellValue("Dependency Injection");
        exampleRow.createCell(7).setCellValue("Aspect-Oriented Programming");
        exampleRow.createCell(8).setCellValue("Transaction Management");
        exampleRow.createCell(9).setCellValue("All of the above");
        exampleRow.createCell(10).setCellValue("D");
        exampleRow.createCell(11).setCellValue("The core features of the Spring framework include dependency injection, aspect-oriented programming, and transaction management.");

        // Auto-size the column widths
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }

        try (java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream()) {
            workbook.write(out);
            workbook.close();
            return out.toByteArray();
        }
    }
}
