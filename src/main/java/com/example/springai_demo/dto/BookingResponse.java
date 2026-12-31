package com.example.springai_demo.dto;

import com.example.springai_demo.entity.BookingStatus;

import java.time.Instant;

public record BookingResponse(Long id, String destination, Instant departureTime, BookingStatus status) {}
