package com.aws.class3.dynamo.repository;

import com.aws.class3.dynamo.model.CepEntity;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.*;

import java.util.HashMap;
import java.util.Map;

@Repository
public class CepRepository {

    private static final String TABLE_NAME = "Ceps";

    private final DynamoDbClient dynamoDbClient;

    public CepRepository(DynamoDbClient dynamoDbClient) {
        this.dynamoDbClient = dynamoDbClient;
    }

    public void salvar(CepEntity entity) {
        Map<String, AttributeValue> item = new HashMap<>();
        item.put("cep", AttributeValue.builder().s(entity.getCep()).build());
        item.put("logradouro", AttributeValue.builder().s(nullToEmpty(entity.getLogradouro())).build());
        item.put("bairro", AttributeValue.builder().s(nullToEmpty(entity.getBairro())).build());
        item.put("localidade", AttributeValue.builder().s(nullToEmpty(entity.getLocalidade())).build());
        item.put("uf", AttributeValue.builder().s(nullToEmpty(entity.getUf())).build());

        dynamoDbClient.putItem(PutItemRequest.builder()
                .tableName(TABLE_NAME)
                .item(item)
                .build());
    }

    public CepEntity buscarPorCep(String cep) {
        Map<String, AttributeValue> key = new HashMap<>();
        key.put("cep", AttributeValue.builder().s(cep).build());

        GetItemResponse response = dynamoDbClient.getItem(GetItemRequest.builder()
                .tableName(TABLE_NAME)
                .key(key)
                .build());

        if (!response.hasItem()) {
            return null;
        }

        Map<String, AttributeValue> item = response.item();
        CepEntity entity = new CepEntity();
        entity.setCep(item.get("cep").s());
        entity.setLogradouro(getOrEmpty(item, "logradouro"));
        entity.setBairro(getOrEmpty(item, "bairro"));
        entity.setLocalidade(getOrEmpty(item, "localidade"));
        entity.setUf(getOrEmpty(item, "uf"));
        return entity;
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private String getOrEmpty(Map<String, AttributeValue> item, String key) {
        AttributeValue value = item.get(key);
        return value != null ? value.s() : "";
    }
}