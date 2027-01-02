package com.example.bookwishlist.dto;

public record BookRequest(String title, String author, String genre, String priority, Boolean purchased) {
}
