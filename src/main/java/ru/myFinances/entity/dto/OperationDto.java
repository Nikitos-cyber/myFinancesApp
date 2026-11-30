package ru.myFinances.entity.dto;

import ru.myFinances.entity.Operations;

import java.util.List;

public class OperationDto {
    private final List<Operations> operations;

    public OperationDto(List<Operations> operations){
        this.operations = operations == null ? List.of() : List.copyOf(operations);
    }

    public List<Operations> getAllOperations(){
        return operations;
    }

}
