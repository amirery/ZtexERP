package com.example.app.modules.priceapprovaldetail.controller;

import com.example.app.common.web.ApiResponse;
import com.example.app.common.web.PageResponse;
import com.example.app.modules.priceapprovaldetail.dto.PriceApprovalDetailQueryRequest;
import com.example.app.modules.priceapprovaldetail.service.PriceApprovalDetailService;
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
@RequestMapping("/api/price-approval-details")
public class PriceApprovalDetailController {

    private static final DateTimeFormatter EXPORT_FILE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final PriceApprovalDetailService priceApprovalDetailService;

    public PriceApprovalDetailController(PriceApprovalDetailService priceApprovalDetailService) {
        this.priceApprovalDetailService = priceApprovalDetailService;
    }

    @GetMapping
    public ApiResponse<PageResponse<Map<String, Object>>> list(
            @RequestParam(value = "pageNum", defaultValue = "1") int pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") int pageSize,
            @RequestParam(value = "priceBatch", required = false) String priceBatch,
            @RequestParam(value = "customerShortName", required = false) String customerShortName,
            @RequestParam(value = "productNo", required = false) String productNo,
            @RequestParam(value = "creatorName", required = false) String creatorName,
            @RequestParam(value = "approvalStatus", required = false) String approvalStatus) {
        PriceApprovalDetailQueryRequest query = new PriceApprovalDetailQueryRequest();
        query.setPageNum(pageNum);
        query.setPageSize(pageSize);
        query.setPriceBatch(priceBatch);
        query.setCustomerShortName(customerShortName);
        query.setProductNo(productNo);
        query.setCreatorName(creatorName);
        query.setApprovalStatus(approvalStatus);
        return ApiResponse.ok(priceApprovalDetailService.list(query));
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> export() {
        byte[] content = priceApprovalDetailService.exportAll();
        String fileName = "价格审批明细" + LocalDateTime.now().format(EXPORT_FILE_TIME_FORMATTER) + ".xlsx";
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
        return ApiResponse.ok(priceApprovalDetailService.getById(id));
    }

    @PostMapping
    public ApiResponse<Map<String, Object>> create(@RequestBody Map<String, Object> request) {
        return ApiResponse.ok(priceApprovalDetailService.create(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<Map<String, Object>> update(@PathVariable("id") Integer id,
                                                   @RequestBody Map<String, Object> request) {
        return ApiResponse.ok(priceApprovalDetailService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable("id") Integer id) {
        priceApprovalDetailService.delete(id);
        return ApiResponse.okMessage("价格审批明细已删除");
    }
}
