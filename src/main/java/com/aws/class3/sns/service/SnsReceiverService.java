package com.aws.class3.sns.service;

import com.aws.class3.dynamo.model.CepEntity;
import com.aws.class3.dynamo.repository.CepRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sns.model.ConfirmSubscriptionRequest;

@Service
public class SnsReceiverService {

    private static final Logger log = LoggerFactory.getLogger(SnsReceiverService.class);

    private final SnsClient snsClient;
    private final CepRepository cepRepository;
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public SnsReceiverService(SnsClient snsClient, CepRepository cepRepository) {
        this.snsClient = snsClient;
        this.cepRepository = cepRepository;
    }

    public String confirmSubscription(JsonNode payload) {

        String topicArn = payload.get("TopicArn").asText();
        String token = payload.get("Token").asText();

        snsClient.confirmSubscription(ConfirmSubscriptionRequest.builder()
                .topicArn(topicArn)
                .token(token)
                .build());

        log.info("Inscrição confirmada automaticamente para topic: {}", topicArn);

        return "Subscription confirmed";
    }

    public String processNotification(JsonNode payload) {

        String message = payload.get("Message").asText();
        String cep = message.replaceAll("[^0-9]", "");

        log.info("CEP recebido via SNS: {}", cep);

        if (cep.length() != 8) {
            log.warn("CEP inválido recebido: {}", cep);
            return "CEP inválido: " + cep;
        }

        try {
            String url = "https://viacep.com.br/ws/" + cep + "/json/";
            String response = restTemplate.getForObject(url, String.class);
            JsonNode viaCepData = objectMapper.readTree(response);

            if (viaCepData.has("erro")) {
                log.warn("CEP não encontrado na base do ViaCEP: {}", cep);
                return "CEP não encontrado: " + cep;
            }

            CepEntity entity = new CepEntity();
            entity.setCep(cep);
            entity.setLogradouro(viaCepData.path("logradouro").asText(""));
            entity.setBairro(viaCepData.path("bairro").asText(""));
            entity.setLocalidade(viaCepData.path("localidade").asText(""));
            entity.setUf(viaCepData.path("uf").asText(""));

            cepRepository.salvar(entity);

            log.info("CEP {} salvo no DynamoDB com sucesso", cep);

            return "CEP processado e salvo: " + cep;

        } catch (Exception e) {
            log.error("Erro ao processar CEP {}: {}", cep, e.getMessage());
            return "Erro ao processar CEP: " + cep;
        }
    }
}