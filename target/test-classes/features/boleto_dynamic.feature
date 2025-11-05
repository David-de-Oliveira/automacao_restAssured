
Feature: Testes dinâmicos de boleto usando regras

  Background:
    Given que eu tenho o endpoint "/post"
    And que carreguei as regras de boleto de "data/boletoRules.json"

  Scenario: Enviar boleto válido gerado a partir das regras
    When eu gero dados validos e envio
    Then o retorno deve ser 200

  Scenario: Enviar boletos inválidos (um caso por campo com múltiplas variações)
    When eu gero e envio casos invalidos por campo
    Then o retorno deve ser 400
