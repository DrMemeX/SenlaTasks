package ru.senla.web.mapper;

import features.requests.Request;
import ru.senla.web.dto.request.RequestDto;

import java.util.stream.Collectors;

public final class RequestMapper {
    private RequestMapper() {
    }

    public static RequestDto toDto(Request request) {
        if (request == null) return null;
        RequestDto dto = new RequestDto();
        dto.setId(request.getId());
        dto.setResolved(request.isResolved());

        if (request.getBook() != null) {
            dto.setBook(BookMapper.toDto(request.getBook()));
        }

        if (request.getWaitingOrders() != null) {
            dto.setWaitingOrders(request.getWaitingOrders().stream()
                    .map(OrderMapper::toDto)
                    .collect(Collectors.toList()));
        }

        return dto;
    }
}