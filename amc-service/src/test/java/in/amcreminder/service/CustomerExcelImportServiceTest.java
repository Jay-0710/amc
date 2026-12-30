package in.amcreminder.service;

import in.amcreminder.model.entity.Customer;
import in.amcreminder.model.entity.User;
import in.amcreminder.model.response.CustomerImportResultDto;
import in.amcreminder.repository.CustomerDao;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class CustomerExcelImportServiceTest {

    @Mock
    private CustomerDao customerDao;

    @Mock
    private IAmcRequestContextFacade contextFacade;

    @InjectMocks
    private CustomerExcelImportService importService;

    private static final String COMPANY_ID = "comp-123";
    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = User.builder().companyId(COMPANY_ID).firstName("Admin").build();
        testUser.set_id("usr-1");

        lenient().when(contextFacade.getCompanyId()).thenReturn(COMPANY_ID);
        lenient().when(contextFacade.getUser()).thenReturn(testUser);
    }

    @Test
    @DisplayName("Generate template produces valid Excel workbook with correct headers")
    void testGenerateTemplateProducesValidExcel() throws IOException {
        byte[] templateBytes = importService.generateTemplate();
        assertNotNull(templateBytes);
        assertTrue(templateBytes.length > 0);

        try (Workbook workbook = WorkbookFactory.create(new ByteArrayInputStream(templateBytes))) {
            Sheet sheet = workbook.getSheet("Customers");
            assertNotNull(sheet);
            Row headerRow = sheet.getRow(0);
            assertNotNull(headerRow);
            assertEquals("Customer Name*", headerRow.getCell(0).getStringCellValue());
            assertEquals("Phone*", headerRow.getCell(1).getStringCellValue());
            assertEquals("Alternate Phone", headerRow.getCell(2).getStringCellValue());
            assertEquals("Email", headerRow.getCell(3).getStringCellValue());
            assertEquals("Address", headerRow.getCell(4).getStringCellValue());
            assertEquals("City", headerRow.getCell(5).getStringCellValue());
            assertEquals("State", headerRow.getCell(6).getStringCellValue());
            assertEquals("Pincode", headerRow.getCell(7).getStringCellValue());
            assertEquals("Notes", headerRow.getCell(8).getStringCellValue());
        }
    }

    @Test
    @DisplayName("Import valid customer rows creates Customer entities scoped to companyId")
    void testImportCustomersSuccess() throws IOException {
        byte[] excelBytes = createExcelWorkbook(
                new String[]{"Customer Name*", "Phone*", "Alternate Phone", "Email", "Address", "City", "State", "Pincode", "Notes"},
                new Object[][]{
                        {"Rajesh Sharma", "9876543210", "9876543211", "rajesh@example.com", "123 MG Road", "Bangalore", "Karnataka", "560001", "VIP client"},
                        {"Pooja Patel", "9123456780", null, "pooja@example.com", "456 SG Highway", "Ahmedabad", "Gujarat", "380015", "Call in morning"}
                }
        );

        MockMultipartFile file = new MockMultipartFile(
                "file", "customers.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                excelBytes
        );

        when(customerDao.findByPhone(any(), eq(COMPANY_ID))).thenReturn(null);
        when(customerDao.generateCustomerCode(COMPANY_ID)).thenReturn("CUST-0001", "CUST-0002");

        CustomerImportResultDto result = importService.importCustomers(file);

        assertEquals(2, result.getTotalRows());
        assertEquals(2, result.getSuccessCount());
        assertEquals(0, result.getFailedCount());
        assertTrue(result.getErrors().isEmpty());

        verify(customerDao, times(2)).insert(any(Customer.class), any());
    }

    @Test
    @DisplayName("Import rejects rows with missing name, invalid phone, or duplicate phone")
    void testImportCustomersValidationErrors() throws IOException {
        byte[] excelBytes = createExcelWorkbook(
                new String[]{"Customer Name*", "Phone*", "Alternate Phone", "Email", "Address", "City", "State", "Pincode", "Notes"},
                new Object[][]{
                        {"", "9876543210", null, null, null, null, null, null, null}, // Missing name
                        {"Alice Brown", "12345", null, null, null, null, null, null, null}, // Invalid phone length (< 10)
                        {"Bob Smith", "9876543210", null, null, null, null, null, null, null} // Existing phone in DB
                }
        );

        MockMultipartFile file = new MockMultipartFile(
                "file", "customers.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                excelBytes
        );

        Customer existingCustomer = Customer.builder().phone("9876543210").companyId(COMPANY_ID).build();
        when(customerDao.findByPhone("9876543210", COMPANY_ID)).thenReturn(existingCustomer);

        CustomerImportResultDto result = importService.importCustomers(file);

        assertEquals(3, result.getTotalRows());
        assertEquals(0, result.getSuccessCount());
        assertEquals(3, result.getFailedCount());
        assertEquals(3, result.getErrors().size());

        assertEquals("Customer name is required", result.getErrors().get(0).getReason());
        assertEquals("Phone number must have at least 10 digits", result.getErrors().get(1).getReason());
        assertEquals("Customer with this phone number already exists", result.getErrors().get(2).getReason());

        verify(customerDao, never()).insert(any(Customer.class), any());
    }

    private byte[] createExcelWorkbook(String[] headers, Object[][] rows) throws IOException {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Customers");

            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                headerRow.createCell(i).setCellValue(headers[i]);
            }

            for (int r = 0; r < rows.length; r++) {
                Row row = sheet.createRow(r + 1);
                for (int c = 0; c < rows[r].length; c++) {
                    Object val = rows[r][c];
                    if (val != null) {
                        row.createCell(c).setCellValue(val.toString());
                    }
                }
            }

            workbook.write(out);
            return out.toByteArray();
        }
    }
}
