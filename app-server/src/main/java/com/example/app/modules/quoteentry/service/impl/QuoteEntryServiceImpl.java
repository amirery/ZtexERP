package com.example.app.modules.quoteentry.service.impl;

import com.example.app.common.security.CurrentUserService;
import com.example.app.common.web.BusinessException;
import com.example.app.common.web.PageResponse;
import com.example.app.modules.quoteentry.dto.QuoteEntryQueryRequest;
import com.example.app.modules.quoteentry.mapper.QuoteEntryMapper;
import com.example.app.modules.quoteentry.service.QuoteEntryService;
import com.example.app.modules.userdatapermission.service.UserDataPermissionService;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class QuoteEntryServiceImpl implements QuoteEntryService {

    private static final ZoneId APP_ZONE_ID = ZoneId.systemDefault();
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private static final String KEY_ID = "ID";
    private static final String KEY_QUOTE_NO = "\u62a5\u4ef7\u5355\u53f7";
    private static final String KEY_REFERENCE_IMAGE = "\u53c2\u8003\u56fe\u7247";
    private static final String KEY_SALESMAN_NAME = "\u4e1a\u52a1\u5458\u540d\u79f0";
    private static final String KEY_USERS = "\u4f7f\u7528\u4eba\u5458";
    private static final String KEY_DATE = "\u65e5\u671f";
    private static final String KEY_COUNTRY = "\u56fd\u522b";
    private static final String KEY_CURRENCY = "\u5916\u5e01\u5e01\u522b";
    private static final String KEY_EXCHANGE_RATE = "\u6298\u4eba\u6c11\u5e01\u6c47\u7387";
    private static final String KEY_RECORDER = "\u5f55\u5165\u5458";
    private static final String KEY_PRICE_CONDITION = "\u4ef7\u683c\u6761\u4ef6";
    private static final String KEY_DEPARTMENT_CODE = "\u90e8\u95e8\u7f16\u53f7";
    private static final String KEY_DEPARTMENT_NAME = "\u90e8\u95e8\u540d\u79f0";
    private static final String KEY_SALESMAN_CODE = "\u4e1a\u52a1\u5458\u7f16\u53f7";
    private static final String KEY_STATUS = "\u7b7e\u5ba1\u72b6\u6001";
    private static final String KEY_CUSTOMER_PRODUCT_NO = "\u5ba2\u6237\u5546\u54c1\u7f16\u53f7";
    private static final String KEY_PRODUCT_NO = "\u4ea7\u54c1\u7f16\u53f7";
    private static final String KEY_CATEGORY = "\u7c7b\u522b";
    private static final String KEY_PRODUCT_CATEGORY = "\u4ea7\u54c1\u7c7b\u522b";
    private static final String KEY_PATTERN_NAME = "\u82b1\u578b\u540d\u79f0";
    private static final String KEY_PATTERN_EN_NAME = "\u82b1\u578b\u82f1\u6587\u540d\u79f0";
    private static final String KEY_PRODUCT_SPEC = "\u4ea7\u54c1\u89c4\u683c";
    private static final String KEY_FABRIC_REQUIREMENT = "\u9762\u6599\u8981\u6c42";
    private static final String KEY_WORKMANSHIP_REQUIREMENT = "\u505a\u5de5\u8981\u6c42";
    private static final String KEY_PACKAGING_REQUIREMENT = "\u5305\u88c5\u8981\u6c42";
    private static final String KEY_UNIT_PRICE = "\u4ea7\u54c1\u5355\u4ef7";
    private static final String KEY_COMMISSION = "\u542b\u4f63";
    private static final String KEY_QUOTER = "\u62a5\u4ef7\u4eba";
    private static final String KEY_VALID_UNTIL = "\u62a5\u4ef7\u6709\u6548\u671f";
    private static final String KEY_MIN_ORDER_QTY = "\u8d77\u8ba2\u91cf";
    private static final String KEY_COLOR = "\u989c\u8272";
    private static final String KEY_PRODUCT_NAME = "\u4ea7\u54c1\u540d\u79f0";
    private static final String MASTER_TABLE_NAME = "\u62a5\u4ef7\u5355";
    private static final String EXPORT_SHEET_NAME = "\u62a5\u4ef7\u5355\u660e\u7ec6";

    private static final List<String> EXPORT_COLUMNS = Arrays.asList(
            KEY_QUOTE_NO, KEY_DATE, KEY_COUNTRY, "\u5ba2\u6237\u7b80\u79f0", "\u5ba2\u6237\u540d\u79f0", KEY_CURRENCY,
            KEY_EXCHANGE_RATE, KEY_RECORDER, KEY_CUSTOMER_PRODUCT_NO, KEY_PRODUCT_NO, KEY_CATEGORY,
            KEY_PRODUCT_CATEGORY, KEY_PATTERN_NAME, KEY_PATTERN_EN_NAME, KEY_PRODUCT_SPEC, KEY_FABRIC_REQUIREMENT,
            KEY_WORKMANSHIP_REQUIREMENT, KEY_PACKAGING_REQUIREMENT, KEY_PRICE_CONDITION, KEY_UNIT_PRICE,
            KEY_COMMISSION, KEY_QUOTER, KEY_VALID_UNTIL, KEY_MIN_ORDER_QTY, KEY_COLOR, KEY_PRODUCT_NAME,
            KEY_SALESMAN_NAME, KEY_DEPARTMENT_NAME, KEY_STATUS
    );

    private final QuoteEntryMapper quoteEntryMapper;
    private final UserDataPermissionService userDataPermissionService;
    private final CurrentUserService currentUserService;

    public QuoteEntryServiceImpl(QuoteEntryMapper quoteEntryMapper,
                                 UserDataPermissionService userDataPermissionService,
                                 CurrentUserService currentUserService) {
        this.quoteEntryMapper = quoteEntryMapper;
        this.userDataPermissionService = userDataPermissionService;
        this.currentUserService = currentUserService;
    }

    @Override
    public PageResponse<Map<String, Object>> list(QuoteEntryQueryRequest query) {
        String currentUserName = currentUserService.getCurrentUserName();
        Set<String> viewableOwners = userDataPermissionService.getViewableOwners(currentUserName, MASTER_TABLE_NAME);
        if (viewableOwners.isEmpty()) {
            return new PageResponse<>(List.of(), 0, query.getPageNum(), query.getPageSize());
        }

        query.setViewableOwnerNames(viewableOwners);
        int offset = (query.getPageNum() - 1) * query.getPageSize();
        long total = quoteEntryMapper.count(query);
        List<Map<String, Object>> list = quoteEntryMapper.findExpandedPage(query, offset, query.getPageSize());
        normalizeBooleanFields(list);
        return new PageResponse<>(list, total, query.getPageNum(), query.getPageSize());
    }

    @Override
    public byte[] export(QuoteEntryQueryRequest query) {
        String currentUserName = currentUserService.getCurrentUserName();
        Set<String> viewableOwners = userDataPermissionService.getViewableOwners(currentUserName, MASTER_TABLE_NAME);
        if (viewableOwners.isEmpty()) {
            return buildWorkbook(List.of());
        }

        query.setViewableOwnerNames(viewableOwners);
        return buildWorkbook(quoteEntryMapper.findExpandedList(query));
    }

    @Override
    public Map<String, Object> getById(Integer id) {
        String currentUserName = currentUserService.getCurrentUserName();
        Map<String, Object> header = requireHeaderById(id);
        ensureCanView(currentUserName, header);
        return buildDetailResponse(header);
    }

    @Override
    @Transactional
    public Map<String, Object> create(Map<String, Object> request) {
        String currentUserName = currentUserService.getCurrentUserName();
        Map<String, Object> header = normalizeHeader(request == null ? null : request.get("header"));
        fillDefaultOwner(header, currentUserName);
        fillDefaultUsers(header, currentUserName);
        ensureCanEdit(currentUserName, header);

        String quoteNo = getText(header.get(KEY_QUOTE_NO));
        if (!StringUtils.hasText(quoteNo)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "\u62a5\u4ef7\u5355\u53f7\u4e0d\u80fd\u4e3a\u7a7a");
        }
        if (quoteEntryMapper.findHeaderByQuoteNo(quoteNo) != null) {
            throw new BusinessException(HttpStatus.CONFLICT, "\u62a5\u4ef7\u5355\u53f7\u5df2\u5b58\u5728: " + quoteNo);
        }

        quoteEntryMapper.insertHeader(header);
        Integer id = asInteger(header.get(KEY_ID));
        if (id == null) {
            Map<String, Object> createdHeader = quoteEntryMapper.findHeaderByQuoteNo(quoteNo);
            id = createdHeader == null ? null : asInteger(createdHeader.get(KEY_ID));
        }
        if (id == null) {
            throw new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR, "\u521b\u5efa\u62a5\u4ef7\u5355\u540e\u672a\u8fd4\u56de\u4e3b\u952e");
        }

        insertDetails(quoteNo, normalizeDetails(request == null ? null : request.get("details")));
        return getById(id);
    }

    @Override
    @Transactional
    public Map<String, Object> update(Integer id, Map<String, Object> request) {
        String currentUserName = currentUserService.getCurrentUserName();
        Map<String, Object> existing = requireHeaderById(id);
        ensureCanEdit(currentUserName, existing);

        Map<String, Object> mergedHeader = new LinkedHashMap<>(existing);
        mergedHeader.putAll(normalizeHeader(request == null ? null : request.get("header")));
        mergedHeader.put(KEY_ID, id);
        fillDefaultOwner(mergedHeader, currentUserName);
        fillDefaultUsers(mergedHeader, currentUserName);
        ensureCanEdit(currentUserName, mergedHeader);

        String originalQuoteNo = getText(existing.get(KEY_QUOTE_NO));
        String targetQuoteNo = getText(mergedHeader.get(KEY_QUOTE_NO));
        if (!StringUtils.hasText(targetQuoteNo)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "\u62a5\u4ef7\u5355\u53f7\u4e0d\u80fd\u4e3a\u7a7a");
        }

        Map<String, Object> duplicated = quoteEntryMapper.findHeaderByQuoteNo(targetQuoteNo);
        if (duplicated != null && !Objects.equals(asInteger(duplicated.get(KEY_ID)), id)) {
            throw new BusinessException(HttpStatus.CONFLICT, "\u62a5\u4ef7\u5355\u53f7\u5df2\u5b58\u5728: " + targetQuoteNo);
        }

        quoteEntryMapper.updateHeaderById(id, mergedHeader);
        quoteEntryMapper.deleteDetailsByQuoteNo(originalQuoteNo);
        insertDetails(targetQuoteNo, normalizeDetails(request == null ? null : request.get("details")));
        return getById(id);
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        String currentUserName = currentUserService.getCurrentUserName();
        Map<String, Object> existing = requireHeaderById(id);
        ensureCanEdit(currentUserName, existing);
        quoteEntryMapper.deleteDetailsByQuoteNo(getText(existing.get(KEY_QUOTE_NO)));
        quoteEntryMapper.deleteHeaderById(id);
    }

    private Map<String, Object> buildDetailResponse(Map<String, Object> header) {
        Map<String, Object> result = new LinkedHashMap<>();
        normalizeBooleanFields(header);
        List<Map<String, Object>> details = quoteEntryMapper.findDetailsByQuoteNo(getText(header.get(KEY_QUOTE_NO)));
        normalizeBooleanFields(details);
        result.put("header", header);
        result.put("details", details);
        return result;
    }

    private byte[] buildWorkbook(List<Map<String, Object>> rows) {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet(EXPORT_SHEET_NAME);
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            Row headerRow = sheet.createRow(0);
            for (int index = 0; index < EXPORT_COLUMNS.size(); index++) {
                Cell cell = headerRow.createCell(index);
                cell.setCellValue(EXPORT_COLUMNS.get(index));
                cell.setCellStyle(headerStyle);
            }

            for (int rowIndex = 0; rowIndex < rows.size(); rowIndex++) {
                Row row = sheet.createRow(rowIndex + 1);
                Map<String, Object> data = rows.get(rowIndex);
                for (int columnIndex = 0; columnIndex < EXPORT_COLUMNS.size(); columnIndex++) {
                    row.createCell(columnIndex).setCellValue(formatExportValue(data.get(EXPORT_COLUMNS.get(columnIndex))));
                }
            }

            for (int index = 0; index < EXPORT_COLUMNS.size(); index++) {
                sheet.setColumnWidth(index, Math.min(40, Math.max(12, EXPORT_COLUMNS.get(index).length() + 6)) * 256);
            }

            workbook.write(outputStream);
            return outputStream.toByteArray();
        } catch (IOException exception) {
            throw new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR, "\u5bfc\u51fa\u62a5\u4ef7\u5355\u660e\u7ec6\u5931\u8d25");
        }
    }

    private String formatExportValue(Object value) {
        if (value == null || value instanceof byte[]) {
            return "";
        }
        if (value instanceof Boolean booleanValue) {
            return booleanValue ? "1" : "0";
        }
        return String.valueOf(value);
    }

    private void normalizeBooleanFields(List<Map<String, Object>> rows) {
        if (rows == null) {
            return;
        }
        for (Map<String, Object> row : rows) {
            normalizeBooleanFields(row);
        }
    }

    private void normalizeBooleanFields(Map<String, Object> row) {
        if (row == null) {
            return;
        }
        row.replaceAll((key, value) -> {
            if (value instanceof Boolean booleanValue) {
                return booleanValue ? 1 : 0;
            }
            return normalizeDateTimeValue(value);
        });
    }

    private Object normalizeDateTimeValue(Object value) {
        if (value instanceof Timestamp timestamp) {
            return timestamp.toLocalDateTime().format(DATE_TIME_FORMATTER);
        }
        if (value instanceof LocalDateTime localDateTime) {
            return localDateTime.format(DATE_TIME_FORMATTER);
        }
        if (value instanceof LocalDate localDate) {
            return localDate.format(DATE_FORMATTER);
        }
        if (value instanceof OffsetDateTime offsetDateTime) {
            return offsetDateTime.toLocalDateTime().format(DATE_TIME_FORMATTER);
        }
        if (value instanceof Instant instant) {
            return LocalDateTime.ofInstant(instant, APP_ZONE_ID).format(DATE_TIME_FORMATTER);
        }
        if (value instanceof Date date) {
            return LocalDateTime.ofInstant(date.toInstant(), APP_ZONE_ID).format(DATE_TIME_FORMATTER);
        }
        return value;
    }

    private Map<String, Object> requireHeaderById(Integer id) {
        Map<String, Object> header = quoteEntryMapper.findHeaderById(id);
        if (header == null) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "\u62a5\u4ef7\u5355\u4e0d\u5b58\u5728: " + id);
        }
        return header;
    }

    private Map<String, Object> normalizeHeader(Object source) {
        Map<String, Object> header = new LinkedHashMap<>();
        if (source instanceof Map<?, ?> sourceMap) {
            sourceMap.forEach((key, value) -> header.put(String.valueOf(key), value));
        }
        header.remove(KEY_ID);
        return header;
    }

    private List<Map<String, Object>> normalizeDetails(Object source) {
        List<Map<String, Object>> details = new ArrayList<>();
        if (!(source instanceof List<?> sourceList)) {
            return details;
        }
        for (Object item : sourceList) {
            if (!(item instanceof Map<?, ?> sourceMap)) {
                continue;
            }
            Map<String, Object> detail = new LinkedHashMap<>();
            sourceMap.forEach((key, value) -> detail.put(String.valueOf(key), value));
            detail.remove(KEY_ID);
            detail.put(KEY_REFERENCE_IMAGE, normalizeReferenceImage(detail.get(KEY_REFERENCE_IMAGE)));
            details.add(detail);
        }
        return details;
    }

    private byte[] normalizeReferenceImage(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof byte[] bytes) {
            return bytes;
        }
        String text = getText(value);
        if (!StringUtils.hasText(text)) {
            return null;
        }
        String base64 = text;
        int commaIndex = text.indexOf(',');
        if (text.startsWith("data:") && commaIndex >= 0) {
            base64 = text.substring(commaIndex + 1);
        }
        return Base64.getDecoder().decode(base64);
    }

    private void insertDetails(String quoteNo, List<Map<String, Object>> details) {
        for (Map<String, Object> detail : details) {
            Map<String, Object> payload = new LinkedHashMap<>(detail);
            payload.put(KEY_QUOTE_NO, quoteNo);
            quoteEntryMapper.insertDetail(payload);
        }
    }

    private void fillDefaultOwner(Map<String, Object> header, String currentUserName) {
        if (!StringUtils.hasText(getText(header.get(KEY_SALESMAN_NAME)))) {
            header.put(KEY_SALESMAN_NAME, currentUserName);
        }
    }

    private void fillDefaultUsers(Map<String, Object> header, String currentUserName) {
        if (!StringUtils.hasText(getText(header.get(KEY_USERS)))) {
            header.put(KEY_USERS, ";" + currentUserName + ";");
        }
    }

    private void ensureCanView(String currentUserName, Map<String, Object> header) {
        String ownerName = getOwnerName(header);
        if (!userDataPermissionService.canView(currentUserName, MASTER_TABLE_NAME, ownerName)) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "\u65e0\u6743\u67e5\u770b\u8be5\u4e1a\u52a1\u5458\u7684\u6570\u636e: " + ownerName);
        }
    }

    private void ensureCanEdit(String currentUserName, Map<String, Object> header) {
        String ownerName = getOwnerName(header);
        if (!userDataPermissionService.canEdit(currentUserName, MASTER_TABLE_NAME, ownerName)) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "\u65e0\u6743\u7f16\u8f91\u8be5\u4e1a\u52a1\u5458\u7684\u6570\u636e: " + ownerName);
        }
    }

    private String getOwnerName(Map<String, Object> header) {
        String ownerName = getText(header.get(KEY_SALESMAN_NAME));
        if (!StringUtils.hasText(ownerName)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "\u4e1a\u52a1\u5458\u540d\u79f0\u4e0d\u80fd\u4e3a\u7a7a");
        }
        return ownerName;
    }

    private Integer asInteger(Object value) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        if (value == null) {
            return null;
        }
        return Integer.valueOf(String.valueOf(value));
    }

    private Object calculateAmount(Object quantityValue, Object unitPriceValue) {
        return parseNumber(quantityValue) * parseNumber(unitPriceValue);
    }

    private double parseNumber(Object value) {
        if (value instanceof Number number) {
            return number.doubleValue();
        }
        String text = getText(value);
        if (!StringUtils.hasText(text)) {
            return 0D;
        }
        try {
            return Double.parseDouble(text);
        } catch (NumberFormatException ignored) {
            return 0D;
        }
    }

    private String formatMoney(Object value) {
        double number = parseNumber(value);
        if (Math.abs(number) < 0.000001D) {
            return "";
        }
        return String.format("%.2f", number);
    }

    private String formatPlainNumber(Object value) {
        double number = parseNumber(value);
        if (Math.abs(number) < 0.000001D) {
            return "";
        }
        if (Math.rint(number) == number) {
            return String.valueOf((long) number);
        }
        return String.format("%.2f", number);
    }

    private String getText(Object value) {
        return value == null ? null : String.valueOf(value).trim();
    }
}
