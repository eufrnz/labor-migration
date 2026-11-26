package br.com.labor.mapper;

import br.com.labor.dtos.auth.AccountResponse;
import br.com.labor.models.Account;
import br.com.labor.service.FileStorageService;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.beans.factory.annotation.Autowired;

@Mapper
public abstract class AccountMapper {

    @Autowired
    protected FileStorageService storage;

    @Mapping(target = "type", expression = "java(account.type())")
    @Mapping(target = "pictureUrl", expression = "java(storage.publicUrl(account.getPicturePath()))")
    public abstract AccountResponse toResponse(Account account);
}
