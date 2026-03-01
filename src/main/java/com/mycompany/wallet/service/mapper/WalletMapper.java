package com.mycompany.wallet.service.mapper;

import com.mycompany.wallet.domain.User;
import com.mycompany.wallet.domain.Wallet;
import com.mycompany.wallet.service.dto.UserDTO;
import com.mycompany.wallet.service.dto.WalletDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Wallet} and its DTO {@link WalletDTO}.
 */
@Mapper(componentModel = "spring")
public interface WalletMapper extends EntityMapper<WalletDTO, Wallet> {
    @Mapping(target = "user", source = "user", qualifiedByName = "userLogin")
    WalletDTO toDto(Wallet s);

    @Named("userLogin")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "login", source = "login")
    UserDTO toDtoUserLogin(User user);
}
