package test.org.fugerit.java.github.issue.export;

import java.io.IOException;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.fugerit.java.github.issue.export.helper.PoiHelper;
import org.junit.Assert;
import org.junit.Test;

public class TestPoiHelper {

    private static final String PAD = "ABCDEFGHABCDEFGHABCDEFGHABCDEFGHABCDEFGHABCDEFGHABCDEFGHABCDEFGHABCDEFGHABCDEFGHABCDEFGH ";

    @Test
    public void testPrepareCell() {
        StringBuilder buffer = new StringBuilder();
        int length = 0;
        while (length < PoiHelper.MAX_XLS_CELL_LENGTH) {
            buffer.append(PAD);
            length += PAD.length();
        }
        String currentCell = PoiHelper.prepareCell(buffer.toString());
        Assert.assertTrue(currentCell.indexOf("[...]") > 0);
        Assert.assertEquals("", PoiHelper.prepareCell("null"));
        Assert.assertEquals("", PoiHelper.prepareCell(null));
    }

    @Test
    public void testBuildIsoDateFormula() {
        Assert.assertEquals("CONCATENATE(MID(J2, 7, 4), \"-\", MID(J2, 4, 2), \"-\", MID(J2, 1, 2))",
                PoiHelper.buildIsoDateFormula("J", 2));
        Assert.assertEquals("CONCATENATE(MID(L5, 7, 4), \"-\", MID(L5, 4, 2), \"-\", MID(L5, 1, 2))",
                PoiHelper.buildIsoDateFormula("L", 5));
    }

    @Test
    public void testSetFormulaCell() throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("test");
            Row row = sheet.createRow(0);
            String formula = PoiHelper.buildIsoDateFormula("J", 2);
            PoiHelper.setFormulaCell(row, 0, formula);
            Cell c0 = row.getCell(0);
            Assert.assertEquals(CellType.FORMULA, c0.getCellType());
            Assert.assertEquals(formula, c0.getCellFormula());

            PoiHelper.setFormulaCell(row, 1, "");
            Cell c1 = row.getCell(1);
            Assert.assertEquals(CellType.STRING, c1.getCellType());
            Assert.assertEquals("", c1.getStringCellValue());

            PoiHelper.setFormulaCell(row, 0, null);
            Assert.assertEquals(CellType.STRING, row.getCell(0).getCellType());
            Assert.assertEquals("", row.getCell(0).getStringCellValue());
        }
    }

}
