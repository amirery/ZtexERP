package com.example.app.modules.viewformat.service.impl;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.example.app.common.security.CurrentUserService;
import com.example.app.common.web.BusinessException;
import com.example.app.modules.viewformat.dto.ViewFormatColumnRequest;
import com.example.app.modules.viewformat.mapper.ViewFormatMapper;
import com.example.app.modules.viewformat.service.ViewFormatService;

@Service
public class ViewFormatServiceImpl implements ViewFormatService {

    private static final String DETAIL_VIEW_NAME = "TFrmBjd.View1"; //报价单明细
    private static final String LIST_VIEW_NAME = "TFrmBjdMng.ViewMx"; //报价单录入
    private static final String LIST_VIEW_NAME2 = "jgmxsqb.View"; //价格审批明细

    private static final int DEFAULT_BAND_INDEX = 0;

    private static final List<ColumnMeta> DEFAULT_DETAIL_COLUMNS = List.of(
            new ColumnMeta("序号", "序号", 0, 80, 1),
            new ColumnMeta("客户商品编号", "客户商品编号", 1, 120, 1),
            new ColumnMeta("产品编号", "产品编号", 2, 120, 1),
            new ColumnMeta("产品类别", "产品类别", 3, 180, 1),
            new ColumnMeta("产品名称", "产品名称", 4, 150, 1),
            new ColumnMeta("产品规格", "产品规格", 5, 140, 1),
            new ColumnMeta("参考图片", "参考图片", 6, 120, 1),
            new ColumnMeta("花型名称", "花型名称", 7, 140, 1),
            new ColumnMeta("花型英文名称", "花型英文名称", 8, 160, 1),
            new ColumnMeta("颜色", "颜色", 9, 100, 1),
            new ColumnMeta("面料要求", "面料要求", 10, 160, 1),
            new ColumnMeta("做工要求", "做工要求", 11, 160, 1),
            new ColumnMeta("包装要求", "包装要求", 12, 160, 1),
            new ColumnMeta("产品单价", "产品单价", 13, 100, 1),
            new ColumnMeta("含佣", "含佣", 14, 90, 1),
            new ColumnMeta("报价人", "报价人", 15, 100, 1),
            new ColumnMeta("报价有效期", "报价有效期", 16, 160, 1),
            new ColumnMeta("起订量", "起订量", 17, 100, 1)
    );

    private static final List<ColumnMeta> DEFAULT_LIST_COLUMNS = List.of(
            new ColumnMeta("报价单号", "报价单号", 0, 140, 1),
            new ColumnMeta("日期", "日期", 1, 120, 1),
            new ColumnMeta("国别", "国别", 2, 120, 1),
            new ColumnMeta("客户简称", "客户简称", 3, 140, 1),
            new ColumnMeta("客户名称", "客户名称", 4, 180, 1),
            new ColumnMeta("外币币别", "外币币别", 5, 100, 1),
            new ColumnMeta("汇率", "汇率", 6, 100, 1),
            new ColumnMeta("录入员", "录入员", 7, 100, 1),
            new ColumnMeta("客户商品编号", "客户商品编号", 8, 140, 1),
            new ColumnMeta("类别", "类别", 9, 90, 1),
            new ColumnMeta("产品类别", "产品类别", 10, 120, 1),
            new ColumnMeta("花型名称", "花型名称", 11, 140, 1),
            new ColumnMeta("花型英文名称", "花型英文名称", 12, 160, 1),
            new ColumnMeta("产品规格", "产品规格", 13, 160, 1),
            new ColumnMeta("面料要求", "面料要求", 14, 160, 1),
            new ColumnMeta("做工要求", "做工要求", 15, 160, 1),
            new ColumnMeta("包装要求", "包装要求", 16, 160, 1),
            new ColumnMeta("价格条件", "价格条件", 17, 160, 1),
            new ColumnMeta("产品单价", "产品单价", 18, 100, 1),
            new ColumnMeta("含佣", "含佣", 19, 90, 1),
            new ColumnMeta("报价人", "报价人", 20, 100, 1),
            new ColumnMeta("报价部门", "报价部门", 21, 120, 1),
            new ColumnMeta("起订量", "起订量", 22, 100, 1),
            new ColumnMeta("颜色", "颜色", 23, 100, 1),
            new ColumnMeta("产品名称", "产品名称", 24, 160, 1),
            new ColumnMeta("业务员名称", "业务员名称", 25, 120, 1),
            new ColumnMeta("部门名称", "部门名称", 26, 120, 1),
            new ColumnMeta("打印", "打印", 27, 80, 1),
            new ColumnMeta("提交", "提交", 28, 80, 1),
            new ColumnMeta("签审状态", "签审状态", 29, 120, 1),
            new ColumnMeta("BjdID", "BjdID", 30, 120, 1)
    );

    private static final List<ColumnMeta> DEFAULT_LIST_COLUMNS2 = List.of(
        new ColumnMeta("ID", "ID", 0, 100, 1),
        new ColumnMeta("面料", "面料", 1, 100, 1),
        new ColumnMeta("做工", "做工", 2, 100, 1),
        new ColumnMeta("包装", "包装", 3, 100, 1),
        new ColumnMeta("尺寸", "尺寸", 4, 100, 1),
        new ColumnMeta("门幅", "门幅", 5, 100, 1),
        new ColumnMeta("胚布", "胚布", 6, 100, 1),
        new ColumnMeta("缩率", "缩率", 7, 100, 1),
        new ColumnMeta("染费", "染费", 8, 100, 1),
        new ColumnMeta("防水", "防水", 9, 100, 1),
        new ColumnMeta("覆膜", "覆膜", 10, 100, 1),
        new ColumnMeta("面料价格", "面料价格", 11, 100, 1),
        new ColumnMeta("用料", "用料", 12, 100, 1),
        new ColumnMeta("腰", "腰", 13, 100, 1),
        new ColumnMeta("扣", "扣", 14, 100, 1),
        new ColumnMeta("铁/铅线/流", "铁/铅线/流", 15, 100, 1),
        new ColumnMeta("挂钩", "挂钩", 16, 100, 1),
        new ColumnMeta("洗标", "洗标", 17, 100, 1),
        new ColumnMeta("袋子", "袋子", 18, 100, 1),
        new ColumnMeta("彩卡", "彩卡", 19, 100, 1),
        new ColumnMeta("纸箱", "纸箱", 20, 100, 1),
        new ColumnMeta("产品做工", "产品做工", 21, 100, 1),
        new ColumnMeta("利润", "利润", 22, 100, 1),
        new ColumnMeta("报价", "报价", 23, 100, 1),
        new ColumnMeta("提交", "提交", 24, 100, 1)
    );

    private final ViewFormatMapper viewFormatMapper;
    private final CurrentUserService currentUserService;

    public ViewFormatServiceImpl(ViewFormatMapper viewFormatMapper, CurrentUserService currentUserService) {
        this.viewFormatMapper = viewFormatMapper;
        this.currentUserService = currentUserService;
    }

    @Override
    public List<Map<String, Object>> getColumns(String viewName) {
        String normalizedViewName = normalizeSupportedViewName(viewName);
        return getColumnsInternal(normalizedViewName, getDefaultColumns(normalizedViewName));
    }

    @Override
    @Transactional
    public List<Map<String, Object>> saveColumns(String viewName, List<ViewFormatColumnRequest> columns) {
        String normalizedViewName = normalizeSupportedViewName(viewName);
        return saveColumnsInternal(normalizedViewName, getDefaultColumns(normalizedViewName), columns);
    }

    private List<ColumnMeta> getDefaultColumns(String viewName) {
        if (DETAIL_VIEW_NAME.equals(viewName)) {
            return DEFAULT_DETAIL_COLUMNS;
        }
        if (LIST_VIEW_NAME.equals(viewName)) {
            return DEFAULT_LIST_COLUMNS;
        }
        if (LIST_VIEW_NAME2.equals(viewName)) {
            return DEFAULT_LIST_COLUMNS2;
        }
        throw new BusinessException(HttpStatus.BAD_REQUEST, "不支持的ViewName: " + viewName);
    }

    private String normalizeSupportedViewName(String viewName) {
        String normalized = trimToNull(viewName);
        if (DETAIL_VIEW_NAME.equals(normalized) || LIST_VIEW_NAME.equals(normalized) || LIST_VIEW_NAME2.equals(normalized)) {
            return normalized;
        }
        throw new BusinessException(HttpStatus.BAD_REQUEST, "不支持的ViewName: " + viewName);
    }

    private List<Map<String, Object>> getColumnsInternal(String viewName, List<ColumnMeta> defaultColumns) {
        String bindUser = currentUserService.getCurrentUserName();
        List<Map<String, Object>> stored = viewFormatMapper.findByUserAndViewName(bindUser, viewName);
        return mergeWithDefaults(viewName, defaultColumns, stored);
    }

    private List<Map<String, Object>> saveColumnsInternal(
            String viewName,
            List<ColumnMeta> defaultColumns,
            List<ViewFormatColumnRequest> columns) {
        String bindUser = currentUserService.getCurrentUserName();
        if (columns == null || columns.isEmpty()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "列配置不能为空");
        }

        Map<String, ColumnMeta> metaMap = defaultColumns.stream()
                .collect(Collectors.toMap(ColumnMeta::fldName, Function.identity(), (left, right) -> left, LinkedHashMap::new));
        Set<String> seenFldNames = new HashSet<>();
        List<String> supportedFldNames = new ArrayList<>();

        for (ViewFormatColumnRequest request : columns) {
            String fldName = trimToNull(request == null ? null : request.getFldName());
            if (!StringUtils.hasText(fldName)) {
                throw new BusinessException(HttpStatus.BAD_REQUEST, "FldName不能为空");
            }
            if (!seenFldNames.add(fldName)) {
                throw new BusinessException(HttpStatus.BAD_REQUEST, "FldName重复: " + fldName);
            }

            ColumnMeta meta = metaMap.get(fldName);
            if (meta == null) {
                throw new BusinessException(HttpStatus.BAD_REQUEST, "不支持的FldName: " + fldName);
            }

            Map<String, Object> entity = new LinkedHashMap<>();
            entity.put("BindUser", bindUser);
            entity.put("ViewName", viewName);
            entity.put("FldName", fldName);
            entity.put("BandIndex", DEFAULT_BAND_INDEX);
            entity.put("ColCaption", StringUtils.hasText(trimToNull(request.getColCaption()))
                    ? trimToNull(request.getColCaption())
                    : meta.colCaption());
            entity.put("ColIndex", normalizeIndex(request.getColIndex(), meta.defaultColIndex()));
            entity.put("ColWidth", normalizeWidth(request.getColWidth(), meta.defaultWidth()));
            entity.put("ColVisible", normalizeVisible(request.getColVisible(), meta.defaultVisible()));

            int updated = viewFormatMapper.updateByPrimaryKey(entity);
            if (updated == 0) {
                viewFormatMapper.insert(entity);
            }
            supportedFldNames.add(fldName);
        }

        viewFormatMapper.deleteUnsupportedFields(bindUser, viewName, supportedFldNames);
        return getColumnsInternal(viewName, defaultColumns);
    }

    private List<Map<String, Object>> mergeWithDefaults(
            String viewName,
            List<ColumnMeta> defaultColumns,
            List<Map<String, Object>> stored) {
        Map<String, Map<String, Object>> storedMap = new LinkedHashMap<>();
        if (stored != null) {
            for (Map<String, Object> item : stored) {
                String fldName = trimToNull(item == null ? null : item.get("FldName"));
                if (StringUtils.hasText(fldName)) {
                    storedMap.put(fldName, item);
                }
            }
        }

        List<Map<String, Object>> merged = new ArrayList<>();
        int nextIndex = defaultColumns.size();
        for (ColumnMeta meta : defaultColumns) {
            Map<String, Object> result = new LinkedHashMap<>();
            Map<String, Object> storedItem = storedMap.get(meta.fldName());
            result.put("bindUser", currentUserService.getCurrentUserName());
            result.put("viewName", viewName);
            result.put("fldName", meta.fldName());
            result.put("bandIndex", DEFAULT_BAND_INDEX);
            result.put("colCaption", getStringOrDefault(storedItem, "ColCaption", meta.colCaption()));
            result.put("colIndex", getIntegerOrDefault(storedItem, "ColIndex", meta.defaultColIndex(), nextIndex++));
            result.put("colWidth", getIntegerOrDefault(storedItem, "ColWidth", meta.defaultWidth(), meta.defaultWidth()));
            result.put("colVisible", getIntegerOrDefault(storedItem, "ColVisible", meta.defaultVisible(), meta.defaultVisible()));
            merged.add(result);
        }

        merged.sort((left, right) -> Integer.compare(asInt(left.get("colIndex"), 0), asInt(right.get("colIndex"), 0)));
        return merged;
    }

    private String getStringOrDefault(Map<String, Object> source, String key, String defaultValue) {
        String value = trimToNull(source == null ? null : source.get(key));
        return StringUtils.hasText(value) ? value : defaultValue;
    }

    private Integer getIntegerOrDefault(Map<String, Object> source, String key, Integer defaultValue, Integer fallback) {
        Object value = source == null ? null : source.get(key);
        if (value instanceof Boolean booleanValue) {
            return booleanValue ? 1 : 0;
        }
        if (value instanceof Number number) {
            return number.intValue();
        }
        if (value != null) {
            String text = String.valueOf(value).trim();
            if (StringUtils.hasText(text)) {
                if ("true".equalsIgnoreCase(text)) {
                    return 1;
                }
                if ("false".equalsIgnoreCase(text)) {
                    return 0;
                }
                try {
                    return Integer.parseInt(text);
                } catch (NumberFormatException ignored) {
                    return fallback;
                }
            }
        }
        return defaultValue == null ? fallback : defaultValue;
    }

    private int normalizeIndex(Integer value, int defaultValue) {
        return value == null || value < 0 ? defaultValue : value;
    }

    private int normalizeWidth(Integer value, int defaultValue) {
        if (value == null) {
            return defaultValue;
        }
        return Math.max(60, Math.min(600, value));
    }

    private int normalizeVisible(Integer value, int defaultValue) {
        if (value == null) {
            return defaultValue;
        }
        return value == 0 ? 0 : 1;
    }

    private String trimToNull(Object value) {
        if (value == null) {
            return null;
        }
        String text = String.valueOf(value).trim();
        return text.isEmpty() ? null : text;
    }

    private int asInt(Object value, int defaultValue) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        if (value == null) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(String.valueOf(value).trim());
        } catch (NumberFormatException ignored) {
            return defaultValue;
        }
    }

    private record ColumnMeta(String fldName, String colCaption, int defaultColIndex, int defaultWidth, int defaultVisible) {
    }
}
