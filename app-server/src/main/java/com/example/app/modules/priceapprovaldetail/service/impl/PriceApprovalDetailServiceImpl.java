package com.example.app.modules.priceapprovaldetail.service.impl;

import com.example.app.common.security.CurrentUserService;
import com.example.app.common.web.BusinessException;
import com.example.app.common.web.PageResponse;
import com.example.app.modules.priceapprovaldetail.dto.PriceApprovalDetailQueryRequest;
import com.example.app.modules.priceapprovaldetail.mapper.PriceApprovalDetailMapper;
import com.example.app.modules.priceapprovaldetail.service.PriceApprovalDetailService;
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
import java.util.Arrays;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class PriceApprovalDetailServiceImpl implements PriceApprovalDetailService {

    private static final ZoneId APP_ZONE_ID = ZoneId.systemDefault();
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private static final String MASTER_TABLE_NAME = "价格审批表明细";
    private static final String KEY_ID = "ID";
    private static final String KEY_PRICE_BATCH = "价格批次";
    private static final String KEY_CREATOR = "制单人";
    private static final String KEY_EDITOR = "更新人";
    private static final String KEY_CREATED_AT = "新建日期";
    private static final String KEY_UPDATED_AT = "更新日期";
    private static final String KEY_EDITABLE_USERS = "可编辑人";
    private static final String KEY_UUID = "uuid";
    private static final String EXPORT_SHEET_NAME = "价格审批明细";

    private static final List<String> EXPORT_COLUMNS = Arrays.asList(
            "价格批次", "序号", "选择", "客户简称", "产品编号", "客户产品编号", "产品英文名称", "产品中文名称", "产品规格",
            "颜色", "单位", "币别", "单价", "备注", "签审状态", "制单人", "新建日期", "更新日期", "更新人", "可编辑人",
            "历史价格", "uuid", "ID", "面料", "做工", "包装", "尺寸", "门幅", "胚布", "缩率", "染费", "防水", "覆膜",
            "面料价格", "用料", "腰", "扣", "铁/铅线/流", "挂钩", "洗标", "袋子", "彩卡", "纸箱", "产品做工", "利润",
            "报价", "报价单号", "提交"
    );

    private final PriceApprovalDetailMapper priceApprovalDetailMapper;
    private final UserDataPermissionService userDataPermissionService;
    private final CurrentUserService currentUserService;

    public PriceApprovalDetailServiceImpl(PriceApprovalDetailMapper priceApprovalDetailMapper,
                                          UserDataPermissionService userDataPermissionService,
                                          CurrentUserService currentUserService) {
        this.priceApprovalDetailMapper = priceApprovalDetailMapper;
        this.userDataPermissionService = userDataPermissionService;
        this.currentUserService = currentUserService;
    }

    @Override
    public PageResponse<Map<String, Object>> list(PriceApprovalDetailQueryRequest query) {
        String currentUserName = currentUserService.getCurrentUserName();
        Set<String> viewableOwners = userDataPermissionService.getViewableOwners(currentUserName, MASTER_TABLE_NAME);
        if (viewableOwners.isEmpty()) {
            return new PageResponse<>(List.of(), 0, query.getPageNum(), query.getPageSize());
        }

        query.setViewableOwnerNames(viewableOwners);
        int offset = (query.getPageNum() - 1) * query.getPageSize();
        long total = priceApprovalDetailMapper.count(query);
        List<Map<String, Object>> rows = priceApprovalDetailMapper.findPage(query, offset, query.getPageSize());
        normalizeRows(rows);
        return new PageResponse<>(rows, total, query.getPageNum(), query.getPageSize());
    }

    @Override
    public byte[] exportAll() {
        String currentUserName = currentUserService.getCurrentUserName();
        Set<String> viewableOwners = userDataPermissionService.getViewableOwners(currentUserName, MASTER_TABLE_NAME);
        if (viewableOwners.isEmpty()) {
            return buildWorkbook(List.of());
        }

        PriceApprovalDetailQueryRequest query = new PriceApprovalDetailQueryRequest();
        query.setViewableOwnerNames(viewableOwners);
        List<Map<String, Object>> rows = priceApprovalDetailMapper.findList(query);
        normalizeRows(rows);
        return buildWorkbook(rows);
    }

    @Override
    public Map<String, Object> getById(Integer id) {
        String currentUserName = currentUserService.getCurrentUserName();
        Map<String, Object> entity = requireById(id);
        ensureCanView(currentUserName, entity);
        normalizeRow(entity);
        return entity;
    }

    @Override
    public Map<String, Object> create(Map<String, Object> request) {
        String currentUserName = currentUserService.getCurrentUserName();
        Map<String, Object> entity = normalizeRequest(request);
        fillCreateDefaults(entity, currentUserName);
        ensureCanEdit(currentUserName, entity);

        String priceBatch = getText(entity.get(KEY_PRICE_BATCH));
        if (!StringUtils.hasText(priceBatch)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "价格批次不能为空");
        }

        priceApprovalDetailMapper.insert(entity);
        Integer id = asInteger(entity.get(KEY_ID));
        if (id == null) {
            Map<String, Object> created = priceApprovalDetailMapper.findByUuid(getText(entity.get(KEY_UUID)));
            id = created == null ? null : asInteger(created.get(KEY_ID));
        }
        if (id == null) {
            throw new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR, "创建价格审批明细后未返回主键");
        }
        return getById(id);
    }

    @Override
    public Map<String, Object> update(Integer id, Map<String, Object> request) {
        String currentUserName = currentUserService.getCurrentUserName();
        Map<String, Object> existing = requireById(id);
        ensureCanEdit(currentUserName, existing);

        Map<String, Object> entity = new LinkedHashMap<>(existing);
        entity.putAll(normalizeRequest(request));
        entity.put(KEY_ID, id);
        fillUpdateDefaults(entity, existing, currentUserName);
        ensureCanEdit(currentUserName, entity);

        String priceBatch = getText(entity.get(KEY_PRICE_BATCH));
        if (!StringUtils.hasText(priceBatch)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "价格批次不能为空");
        }

        priceApprovalDetailMapper.updateById(id, entity);
        return getById(id);
    }

    @Override
    public void delete(Integer id) {
        String currentUserName = currentUserService.getCurrentUserName();
        Map<String, Object> existing = requireById(id);
        ensureCanEdit(currentUserName, existing);
        priceApprovalDetailMapper.deleteById(id);
    }

    private Map<String, Object> requireById(Integer id) {
        Map<String, Object> entity = priceApprovalDetailMapper.findById(id);
        if (entity == null) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "价格审批明细不存在: " + id);
        }
        return entity;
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
            throw new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR, "导出价格审批明细失败");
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

    private Map<String, Object> normalizeRequest(Map<String, Object> source) {
        Map<String, Object> entity = new LinkedHashMap<>();
        if (source != null) {
            source.forEach((key, value) -> entity.put(String.valueOf(key), value));
        }
        entity.remove(KEY_ID);
        return entity;
    }

    private void fillCreateDefaults(Map<String, Object> entity, String currentUserName) {
        if (!StringUtils.hasText(getText(entity.get(KEY_CREATOR)))) {
            entity.put(KEY_CREATOR, currentUserName);
        }
        if (!StringUtils.hasText(getText(entity.get(KEY_UUID)))) {
            entity.put(KEY_UUID, UUID.randomUUID().toString());
        }
        if (!entity.containsKey(KEY_CREATED_AT) || entity.get(KEY_CREATED_AT) == null) {
            entity.put(KEY_CREATED_AT, LocalDateTime.now());
        }
        entity.put(KEY_UPDATED_AT, LocalDateTime.now());
        entity.put(KEY_EDITOR, currentUserName);
        fillDefaultEditableUsers(entity, currentUserName);
    }

    private void fillUpdateDefaults(Map<String, Object> entity, Map<String, Object> existing, String currentUserName) {
        if (!StringUtils.hasText(getText(entity.get(KEY_CREATOR)))) {
            entity.put(KEY_CREATOR, getText(existing.get(KEY_CREATOR)));
        }
        if (!StringUtils.hasText(getText(entity.get(KEY_UUID)))) {
            entity.put(KEY_UUID, getText(existing.get(KEY_UUID)));
        }
        if (!entity.containsKey(KEY_CREATED_AT) || entity.get(KEY_CREATED_AT) == null) {
            entity.put(KEY_CREATED_AT, existing.get(KEY_CREATED_AT));
        }
        entity.put(KEY_UPDATED_AT, LocalDateTime.now());
        entity.put(KEY_EDITOR, currentUserName);
        fillDefaultEditableUsers(entity, currentUserName);
    }

    private void fillDefaultEditableUsers(Map<String, Object> entity, String currentUserName) {
        if (!StringUtils.hasText(getText(entity.get(KEY_EDITABLE_USERS)))) {
            entity.put(KEY_EDITABLE_USERS, ";" + currentUserName + ";");
        }
    }

    private void ensureCanView(String currentUserName, Map<String, Object> entity) {
        String ownerName = getOwnerName(entity);
        if (!userDataPermissionService.canView(currentUserName, MASTER_TABLE_NAME, ownerName)) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "无权查看该制单人的数据: " + ownerName);
        }
    }

    private void ensureCanEdit(String currentUserName, Map<String, Object> entity) {
        String ownerName = getOwnerName(entity);
        if (!userDataPermissionService.canEdit(currentUserName, MASTER_TABLE_NAME, ownerName)) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "无权编辑该制单人的数据: " + ownerName);
        }
    }

    private String getOwnerName(Map<String, Object> entity) {
        String ownerName = getText(entity.get(KEY_CREATOR));
        if (!StringUtils.hasText(ownerName)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "制单人不能为空");
        }
        return ownerName;
    }

    private void normalizeRows(List<Map<String, Object>> rows) {
        if (rows == null) {
            return;
        }
        rows.forEach(this::normalizeRow);
    }

    private void normalizeRow(Map<String, Object> row) {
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

    private Integer asInteger(Object value) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        if (value == null) {
            return null;
        }
        return Integer.valueOf(String.valueOf(value));
    }

    private String getText(Object value) {
        return value == null ? null : String.valueOf(value).trim();
    }
}
