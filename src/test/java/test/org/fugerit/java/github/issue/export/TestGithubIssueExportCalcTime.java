package test.org.fugerit.java.github.issue.export;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.fugerit.java.core.cli.ArgUtils;
import org.fugerit.java.core.lang.helpers.BooleanUtils;
import org.fugerit.java.github.issue.export.GithubIssueExport;
import org.fugerit.java.github.issue.export.GithubIssueInfo;
import org.junit.Assert;
import org.junit.Test;

public class TestGithubIssueExportCalcTime {

    private static final String TEST_OWNER = "fugerit-org";
    private static final String TEST_REPO = "github-issue-export";
    private static final String LANG_EN = "en";
    private static final String LANG_IT = "it";

    private List<List<String>> buildSampleLines() {
        List<String> closedIssue = Arrays.asList("1", "Closed issue", "closed", "enhancement, ", "fugerit",
                "24/05/2024 10:30", "fugerit", "24/05/2024 10:15", "28/05/2024 16:45", "28/05/2024 16:45", "3",
                "https://github.com/fugerit-org/github-issue-export/issues/1", "Body 1");
        List<String> openIssue = Arrays.asList("2", "Open issue", "open", "-", "-", "-", "fugerit", "01/06/2024 09:00",
                "02/06/2024 11:00", "", "0", "https://github.com/fugerit-org/github-issue-export/issues/2", "Body 2");
        List<String> nullDatesIssue = Arrays.asList("3", "Null dates issue", "open", "-", "-", "-", "fugerit", null, "",
                "null", "0", "https://github.com/fugerit-org/github-issue-export/issues/3", "Body 3");
        return Arrays.asList(closedIssue, openIssue, nullDatesIssue);
    }

    private GithubIssueInfo buildInfo(File outputFile, String lang, String calcTime) throws IOException {
        Properties params = new Properties();
        params.setProperty(GithubIssueExport.ARG_OWNER, TEST_OWNER);
        params.setProperty(GithubIssueExport.ARG_REPO, TEST_REPO);
        params.setProperty(GithubIssueExport.ARG_XLSFILE, outputFile.getAbsolutePath());
        if (lang != null) {
            params.setProperty(GithubIssueExport.ARG_LANG, lang);
        }
        if (calcTime != null) {
            params.setProperty(GithubIssueExport.ARG_CALC_TIME, calcTime);
        }
        return new GithubIssueInfo(params);
    }

    private String normalizeFormula(String formula) {
        return formula.replace(" ", "");
    }

    private void verifyCalcTimeWorkbook(File outputFile, String expectedCreatedHeader, String expectedClosedHeader)
            throws IOException {
        try (FileInputStream fis = new FileInputStream(outputFile); Workbook wb = WorkbookFactory.create(fis)) {
            Sheet sheet = wb.getSheetAt(0);
            Row header = sheet.getRow(0);
            Assert.assertEquals(15, header.getLastCellNum());
            Assert.assertEquals(expectedCreatedHeader, header.getCell(0).getStringCellValue());
            Assert.assertEquals(expectedClosedHeader, header.getCell(1).getStringCellValue());
            Assert.assertEquals("#", header.getCell(2).getStringCellValue());

            // Row 1 (Excel row 2): closed issue
            Row row1 = sheet.getRow(1);
            Assert.assertEquals("1", row1.getCell(2).getStringCellValue());
            Assert.assertEquals("24/05/2024 10:15", row1.getCell(9).getStringCellValue());
            Assert.assertEquals("28/05/2024 16:45", row1.getCell(11).getStringCellValue());
            Cell createdCell1 = row1.getCell(0);
            Assert.assertEquals(CellType.FORMULA, createdCell1.getCellType());
            Assert.assertEquals("CONCATENATE(MID(J2,7,4),\"-\",MID(J2,4,2),\"-\",MID(J2,1,2))",
                    this.normalizeFormula(createdCell1.getCellFormula()));
            Assert.assertEquals("2024-05-24", createdCell1.getStringCellValue());
            Cell closedCell1 = row1.getCell(1);
            Assert.assertEquals(CellType.FORMULA, closedCell1.getCellType());
            Assert.assertEquals("CONCATENATE(MID(L2,7,4),\"-\",MID(L2,4,2),\"-\",MID(L2,1,2))",
                    this.normalizeFormula(closedCell1.getCellFormula()));
            Assert.assertEquals("2024-05-28", closedCell1.getStringCellValue());

            // Row 2 (Excel row 3): open issue (no closed date)
            Row row2 = sheet.getRow(2);
            Cell createdCell2 = row2.getCell(0);
            Assert.assertEquals(CellType.FORMULA, createdCell2.getCellType());
            Assert.assertEquals("CONCATENATE(MID(J3,7,4),\"-\",MID(J3,4,2),\"-\",MID(J3,1,2))",
                    this.normalizeFormula(createdCell2.getCellFormula()));
            Assert.assertEquals("2024-06-01", createdCell2.getStringCellValue());
            Cell closedCell2 = row2.getCell(1);
            Assert.assertEquals(CellType.STRING, closedCell2.getCellType());
            Assert.assertEquals("", closedCell2.getStringCellValue());

            // Row 3 (Excel row 4): null / "null" dates
            Row row3 = sheet.getRow(3);
            Assert.assertEquals(CellType.STRING, row3.getCell(0).getCellType());
            Assert.assertEquals("", row3.getCell(0).getStringCellValue());
            Assert.assertEquals(CellType.STRING, row3.getCell(1).getCellType());
            Assert.assertEquals("", row3.getCell(1).getStringCellValue());
        }
    }

    @Test
    public void testParseArgs() throws IOException {
        Properties pDefault = GithubIssueExport
                .parseArgs(new String[] { ArgUtils.getArgString(GithubIssueExport.ARG_OWNER), TEST_OWNER });
        Assert.assertFalse(new GithubIssueInfo(pDefault).isCalcTime());

        Properties pTrue = GithubIssueExport.parseArgs(
                new String[] { ArgUtils.getArgString(GithubIssueExport.ARG_CALC_TIME), BooleanUtils.BOOLEAN_TRUE });
        Assert.assertTrue(new GithubIssueInfo(pTrue).isCalcTime());

        Properties pFalse = GithubIssueExport.parseArgs(
                new String[] { ArgUtils.getArgString(GithubIssueExport.ARG_CALC_TIME), BooleanUtils.BOOLEAN_FALSE });
        Assert.assertFalse(new GithubIssueInfo(pFalse).isCalcTime());

        Properties pFlagOnly = GithubIssueExport
                .parseArgs(new String[] { ArgUtils.getArgString(GithubIssueExport.ARG_CALC_TIME) });
        Assert.assertTrue(new GithubIssueInfo(pFlagOnly).isCalcTime());

        Properties pShortTrue = GithubIssueExport.parseArgs(new String[] { "-ct", BooleanUtils.BOOLEAN_TRUE });
        Assert.assertTrue(new GithubIssueInfo(pShortTrue).isCalcTime());

        Properties pShortFalse = GithubIssueExport.parseArgs(new String[] { "-ct", BooleanUtils.BOOLEAN_FALSE });
        Assert.assertFalse(new GithubIssueInfo(pShortFalse).isCalcTime());

        Properties pShortFlagOnly = GithubIssueExport.parseArgs(new String[] { "-ct" });
        Assert.assertTrue(new GithubIssueInfo(pShortFlagOnly).isCalcTime());

        Properties pNull = GithubIssueExport.parseArgs(null);
        Assert.assertFalse(new GithubIssueInfo(pNull).isCalcTime());
    }

    @Test
    public void testHandleExcelCalcTimeTrueXlsx() throws IOException {
        File outputFile = new File("target", "test-calc-time-true.xlsx");
        GithubIssueInfo info = this.buildInfo(outputFile, LANG_EN, BooleanUtils.BOOLEAN_TRUE);
        GithubIssueExport.handleExcel(info, this.buildSampleLines());
        Assert.assertTrue(outputFile.exists());
        this.verifyCalcTimeWorkbook(outputFile, "Opening", "Closing");
    }

    @Test
    public void testHandleExcelCalcTimeTrueXls() throws IOException {
        File outputFile = new File("target", "test-calc-time-true.xls");
        GithubIssueInfo info = this.buildInfo(outputFile, LANG_EN, BooleanUtils.BOOLEAN_TRUE);
        GithubIssueExport.handleExcel(info, this.buildSampleLines());
        Assert.assertTrue(outputFile.exists());
        this.verifyCalcTimeWorkbook(outputFile, "Opening", "Closing");
    }

    @Test
    public void testHandleExcelCalcTimeTrueItalianLocale() throws IOException {
        File outputFile = new File("target", "test-calc-time-true-it.xlsx");
        GithubIssueInfo info = this.buildInfo(outputFile, LANG_IT, BooleanUtils.BOOLEAN_TRUE);
        GithubIssueExport.handleExcel(info, this.buildSampleLines());
        Assert.assertTrue(outputFile.exists());
        this.verifyCalcTimeWorkbook(outputFile, "Apertura", "Chiusura");
    }

    @Test
    public void testHandleExcelCalcTimeFalse() throws IOException {
        File outputFile = new File("target", "test-calc-time-false.xlsx");
        GithubIssueInfo info = this.buildInfo(outputFile, LANG_EN, BooleanUtils.BOOLEAN_FALSE);
        GithubIssueExport.handleExcel(info, this.buildSampleLines());
        Assert.assertTrue(outputFile.exists());
        try (FileInputStream fis = new FileInputStream(outputFile); Workbook wb = WorkbookFactory.create(fis)) {
            Sheet sheet = wb.getSheetAt(0);
            Row header = sheet.getRow(0);
            Assert.assertEquals(13, header.getLastCellNum());
            Assert.assertEquals("#", header.getCell(0).getStringCellValue());
            Assert.assertEquals("Creation", header.getCell(7).getStringCellValue());
            Assert.assertEquals("Closed", header.getCell(9).getStringCellValue());
            Row row1 = sheet.getRow(1);
            Assert.assertEquals("1", row1.getCell(0).getStringCellValue());
            Assert.assertEquals("24/05/2024 10:15", row1.getCell(7).getStringCellValue());
            Assert.assertEquals("28/05/2024 16:45", row1.getCell(9).getStringCellValue());
        }
    }

    @Test
    public void testHandleExcelCalcTimeDefault() throws IOException {
        File outputFile = new File("target", "test-calc-time-default.xls");
        GithubIssueInfo info = this.buildInfo(outputFile, LANG_EN, null);
        GithubIssueExport.handleExcel(info, this.buildSampleLines());
        Assert.assertTrue(outputFile.exists());
        try (FileInputStream fis = new FileInputStream(outputFile); Workbook wb = WorkbookFactory.create(fis)) {
            Sheet sheet = wb.getSheetAt(0);
            Assert.assertEquals(13, sheet.getRow(0).getLastCellNum());
            Assert.assertEquals("#", sheet.getRow(0).getCell(0).getStringCellValue());
        }
    }

}
