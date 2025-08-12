package com.bookstore.dto;

public class BestSellingBookDTO {
    private Long bookId;
    private String title;
    private Long totalSold;

    public BestSellingBookDTO(Long bookId, String title, Long totalSold) {
        this.bookId = bookId;
        this.title = title;
        this.totalSold = totalSold;
    }

    // ✅ Getters and Setters
    public Long getBookId() {
        return bookId;
    }

    public void setBookId(Long bookId) {
        this.bookId = bookId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Long getTotalSold() {
        return totalSold;
    }

    public void setTotalSold(Long totalSold) {
        this.totalSold = totalSold;
    }
}
