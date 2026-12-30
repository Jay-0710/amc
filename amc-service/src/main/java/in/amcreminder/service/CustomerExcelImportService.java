package in.amcreminder.service;

import in.amcreminder.enums.CustomerStatus;
import in.amcreminder.lib.exception.model.AmcException;
import in.amcreminder.lib.mongo.common.UserInfo;
import in.amcreminder.model.common.WhatsAppConsentInfo;
import in.amcreminder.model.entity.Customer;
import in.amcreminder.model.entity.User;
import in.amcreminder.model.response.CustomerImportResultDto;
import in.amcreminder.repository.CustomerDao;
import in.amcreminder.util.UserInfoFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomerExcelImportService {

    private final CustomerDao customerDao;
    private final IAmcRequestContextFacade contextFacade;

    public CustomerImportResultDto importCustomers(MultipartFile file) {
        String companyId = contextFacade.getCompanyId();
        User currentUser = contextFacade.getUser();
        UserInfo userInfo = UserInfoFactory.create(currentUser);

        List<CustomerImportResultDto.ImportErrorDetail> errors = new ArrayList<>();
        List<Customer> validCustomers = new ArrayList<>();
        int totalRows = 0;

        try (InputStream is = file.getInputStream(); Workbook workbook = WorkbookFactory.create(is)) {
            Sheet sheet = workbook.getSheetAt(0);
            int physicalRows = sheet.getPhysicalNumberOfRows();

            for (int rowIndex = 1; rowIndex < physicalRows; rowIndex++) {
                Row row = sheet.getRow(rowIndex);
                if (row == null || isRowEmpty(row)) {
                    continue;
                }
                totalRows++;

                String name = getCellValue(row.getCell(0));
                String phone = getCellValue(row.getCell(1));
                String altPhone = getCellValue(row.getCell(2));
                String email = getCellValue(row.getCell(3));
                String address = getCellValue(row.getCell(4));
                String city = getCellValue(row.getCell(5));
                String state = getCellValue(row.getCell(6));
                String pincode = getCellValue(row.getCell(7));
                String notes = getCellValue(row.getCell(8));

                // Validation
                if (StringUtils.isBlank(name)) {
                    errors.add(CustomerImportResultDto.ImportErrorDetail.builder()
                            .rowNumber(rowIndex + 1)
                            .customerName(name)
                            .phone(phone)
                            .reason("Customer name is required")
                            .build());
                    continue;
                }

                if (StringUtils.isBlank(phone)) {
                    errors.add(CustomerImportResultDto.ImportErrorDetail.builder()
                            .rowNumber(rowIndex + 1)
                            .customerName(name)
                            .phone(phone)
                            .reason("Phone number is required")
                            .build());
                    continue;
                }

                String cleanPhone = phone.replaceAll("[^0-9]", "");
                if (cleanPhone.length() < 10) {
                    errors.add(CustomerImportResultDto.ImportErrorDetail.builder()
                            .rowNumber(rowIndex + 1)
                            .customerName(name)
                            .phone(phone)
                            .reason("Phone number must have at least 10 digits")
                            .build());
                    continue;
                }

                Customer existing = customerDao.findByPhone(cleanPhone, companyId);
                if (existing != null) {
                    errors.add(CustomerImportResultDto.ImportErrorDetail.builder()
                            .rowNumber(rowIndex + 1)
                            .customerName(name)
                            .phone(cleanPhone)
                            .reason("Customer with this phone number already exists")
                            .build());
                    continue;
                }

                String customerCode = customerDao.generateCustomerCode(companyId);
                Customer customer = Customer.builder()
                        .companyId(companyId)
                        .customerCode(customerCode)
                        .name(name.trim())
                        .phone(cleanPhone)
                        .alternatePhone(altPhone != null ? altPhone.trim() : null)
                        .email(email != null ? email.trim() : null)
                        .address(address != null ? address.trim() : null)
                        .city(city != null ? city.trim() : null)
                        .state(state != null ? state.trim() : null)
                        .pincode(pincode != null ? pincode.trim() : null)
                        .notes(notes != null ? notes.trim() : null)
                        .source("EXCEL_IMPORT")
                        .status(CustomerStatus.ACTIVE)
                        .whatsAppConsent(WhatsAppConsentInfo.builder()
                                .consented(true)
                                .consentDate(new Date())
                                .source("EXCEL_IMPORT")
                                .build())
                        .build();

                validCustomers.add(customer);
            }

            for (Customer c : validCustomers) {
                customerDao.insert(c, userInfo);
            }

            return CustomerImportResultDto.builder()
                    .totalRows(totalRows)
                    .successCount(validCustomers.size())
                    .failedCount(errors.size())
                    .errors(errors)
                    .build();

        } catch (Exception e) {
            log.error("Failed to parse Excel file: {}", e.getMessage(), e);
            throw AmcException.badRequest("Failed to process Excel file: " + e.getMessage());
        }
    }

    public byte[] generateTemplate() {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Customers");

            // Header style
            CellStyle headerStyle = workbook.createCellStyle();
            Font font = workbook.createFont();
            font.setBold(true);
            font.setColor(IndexedColors.WHITE.getIndex());
            headerStyle.setFont(font);
            headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            Row header = sheet.createRow(0);
            String[] headers = {
                    "Customer Name*", "Phone*", "Alternate Phone", "Email",
                    "Address", "City", "State", "Pincode", "Notes"
            };

            for (int i = 0; i < headers.length; i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, 5000);
            }

            // Sample row
            Row sampleRow = sheet.createRow(1);
            sampleRow.createCell(0).setCellValue("John Doe");
            sampleRow.createCell(1).setCellValue("9876543210");
            sampleRow.createCell(2).setCellValue("9123456780");
            sampleRow.createCell(3).setCellValue("johndoe@example.com");
            sampleRow.createCell(4).setCellValue("Flat 402, Sunshine Towers");
            sampleRow.createCell(5).setCellValue("Mumbai");
            sampleRow.createCell(6).setCellValue("Maharashtra");
            sampleRow.createCell(7).setCellValue("400001");
            sampleRow.createCell(8).setCellValue("Prefers afternoon visits");

            workbook.write(out);
            return out.toByteArray();
        } catch (Exception e) {
            log.error("Failed to generate Excel template: {}", e.getMessage(), e);
            throw new RuntimeException("Error generating template: " + e.getMessage(), e);
        }
    }

    private String getCellValue(Cell cell) {
        if (cell == null) return null;
        if (cell.getCellType() == CellType.STRING) {
            return cell.getStringCellValue();
        } else if (cell.getCellType() == CellType.NUMERIC) {
            long val = (long) cell.getNumericCellValue();
            return String.valueOf(val);
        }
        return null;
    }

    private boolean isRowEmpty(Row row) {
        for (int c = row.getFirstCellNum(); c < row.getLastCellNum(); c++) {
            Cell cell = row.getCell(c);
            if (cell != null && cell.getCellType() != CellType.BLANK && StringUtils.isNotBlank(cell.toString())) {
                return false;
            }
        }
        return true;
    }
}
