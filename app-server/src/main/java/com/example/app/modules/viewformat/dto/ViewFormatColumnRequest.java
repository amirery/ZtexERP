package com.example.app.modules.viewformat.dto;

public class ViewFormatColumnRequest {

    private String fldName;
    private String colCaption;
    private Integer colIndex;
    private Integer colWidth;
    private Integer colVisible;

    public String getFldName() {
        return fldName;
    }

    public void setFldName(String fldName) {
        this.fldName = fldName;
    }

    public String getColCaption() {
        return colCaption;
    }

    public void setColCaption(String colCaption) {
        this.colCaption = colCaption;
    }

    public Integer getColIndex() {
        return colIndex;
    }

    public void setColIndex(Integer colIndex) {
        this.colIndex = colIndex;
    }

    public Integer getColWidth() {
        return colWidth;
    }

    public void setColWidth(Integer colWidth) {
        this.colWidth = colWidth;
    }

    public Integer getColVisible() {
        return colVisible;
    }

    public void setColVisible(Integer colVisible) {
        this.colVisible = colVisible;
    }
}
