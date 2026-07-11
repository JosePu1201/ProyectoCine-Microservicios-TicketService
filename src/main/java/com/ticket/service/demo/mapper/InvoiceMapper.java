package com.ticket.service.demo.mapper;

import com.ticket.service.demo.dto.InvoiceDetailResponseDto;
import com.ticket.service.demo.dto.InvoiceResponseDto;
import com.ticket.service.demo.dto.TicketResponseDto;
import com.ticket.service.demo.model.Invoice;
import com.ticket.service.demo.model.InvoiceDetail;
import com.ticket.service.demo.model.Ticket;
import com.ticket.service.demo.dto.InvoiceWithDetailsResponseDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface InvoiceMapper {

    InvoiceMapper INSTANCE = Mappers.getMapper(InvoiceMapper.class);

    InvoiceResponseDto toDto(Invoice invoice);

    List<InvoiceResponseDto> toDtoList(List<Invoice> invoices);

    InvoiceDetailResponseDto toDto(InvoiceDetail detail);

    TicketResponseDto toDto(Ticket ticket);

    @Mapping(target = "tickets", source = "details")
    InvoiceWithDetailsResponseDto toWithDetailsDto(Invoice invoice);

    default List<TicketResponseDto> mapDetailsToTickets(List<InvoiceDetail> details) {
        if (details == null) {
            return null;
        }
        return details.stream()
                .map(detail -> toDto(detail.getTicket()))
                .toList();
    }
}
