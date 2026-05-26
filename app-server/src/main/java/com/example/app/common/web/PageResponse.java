package com.example.app.common.web;

import java.util.List;

public record PageResponse<T>(List<T> list, long total, int pageNum, int pageSize) {
}
