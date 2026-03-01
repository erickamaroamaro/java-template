package com.mycompany.wallet.service.mapper;

import com.mycompany.wallet.domain.AuditLog;
import com.mycompany.wallet.domain.User;
import com.mycompany.wallet.service.dto.AuditLogDTO;
import com.mycompany.wallet.service.dto.UserDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link AuditLog} and its DTO {@link AuditLogDTO}.
 */
@Mapper(componentModel = "spring")
public interface AuditLogMapper extends EntityMapper<AuditLogDTO, AuditLog> {
    @Mapping(target = "user", source = "user", qualifiedByName = "userLogin")
    AuditLogDTO toDto(AuditLog s);

    @Named("userLogin")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "login", source = "login")
    UserDTO toDtoUserLogin(User user);
}
