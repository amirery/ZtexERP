package com.example.app.modules.quoteentry.controller;

import com.example.app.common.web.ApiResponse;
import com.example.app.common.web.PageResponse;
import com.example.app.modules.quoteentry.dto.QuoteEntryQueryRequest;
import com.example.app.modules.quoteentry.service.QuoteEntryService;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/quote-entries")
public class QuoteEntryController {

    private static final DateTimeFormatter EXPORT_FILE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final QuoteEntryService quoteEntryService;

    public QuoteEntryController(QuoteEntryService quoteEntryService) {
        this.quoteEntryService = quoteEntryService;
    }

    @GetMapping
    public ApiResponse<PageResponse<Map<String, Object>>> list(
            @RequestParam(value = "pageNum", defaultValue = "1") int pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") int pageSize,
            @RequestParam(value = "departmentName", required = false) String departmentName,
            @RequestParam(value = "country", required = false) String country,
            @RequestParam(value = "dateStart", required = false) String dateStart,
            @RequestParam(value = "dateEnd", required = false) String dateEnd,
            @RequestParam(value = "customerShortName", required = false) String customerShortName,
            @RequestParam(value = "productCategory", required = false) String productCategory,
            @RequestParam(value = "productName", required = false) String productName) {
        QuoteEntryQueryRequest query = new QuoteEntryQueryRequest();
        query.setPageNum(pageNum);
        query.setPageSize(pageSize);
        query.setDepartmentName(departmentName);
        query.setCountry(country);
        query.setDateStart(dateStart);
        query.setDateEnd(dateEnd);
        query.setCustomerShortName(customerShortName);
        query.setProductCategory(productCategory);
        query.setProductName(productName);
        return ApiResponse.ok(quoteEntryService.list(query));
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> export(
            @RequestParam(value = "departmentName", required = false) String departmentName,
            @RequestParam(value = "country", required = false) String country,
            @RequestParam(value = "dateStart", required = false) String dateStart,
            @RequestParam(value = "dateEnd", required = false) String dateEnd,
            @RequestParam(value = "customerShortName", required = false) String customerShortName,
            @RequestParam(value = "productCategory", required = false) String productCategory,
            @RequestParam(value = "productName", required = false) String productName) {
        QuoteEntryQueryRequest query = new QuoteEntryQueryRequest();
        query.setDepartmentName(departmentName);
        query.setCountry(country);
        query.setDateStart(dateStart);
        query.setDateEnd(dateEnd);
        query.setCustomerShortName(customerShortName);
        query.setProductCategory(productCategory);
        query.setProductName(productName);

        byte[] content = quoteEntryService.export(query);
        String fileName = "报价单明细" + LocalDateTime.now().format(EXPORT_FILE_TIME_FORMATTER) + ".xlsx";
        ContentDisposition contentDisposition = ContentDisposition.attachment()
                .filename(fileName, StandardCharsets.UTF_8)
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition.toString())
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(content);
    }

    @GetMapping("/{id}")
    public ApiResponse<Map<String, Object>> getById(@PathVariable("id") Integer id) {
        return ApiResponse.ok(quoteEntryService.getById(id));
    }

    @PostMapping
    public ApiResponse<Map<String, Object>> create(@RequestBody Map<String, Object> request) {
        return ApiResponse.ok(quoteEntryService.create(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<Map<String, Object>> update(@PathVariable("id") Integer id,
                                                   @RequestBody Map<String, Object> request) {
        return ApiResponse.ok(quoteEntryService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable("id") Integer id) {
        quoteEntryService.delete(id);
        return ApiResponse.okMessage("报价单已删除");
    }
}
