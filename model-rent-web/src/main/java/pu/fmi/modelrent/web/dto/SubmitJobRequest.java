package pu.fmi.modelrent.web.dto;

/**
 * Тялото на POST /api/jobs:
 * <pre>
 * {"clientName": "ana", "modelName": "maritsa-small-1", "tokens": 10000}
 * </pre>
 *
 * <p>Празният конструктор и setter-ите са за Jackson: той създава обекта и попълва полетата
 * от JSON-а.
 */
public class SubmitJobRequest {

  private String clientName;
  private String modelName;
  private long tokens;

  public SubmitJobRequest() {
  }

  public SubmitJobRequest(String clientName, String modelName, long tokens) {
    this.clientName = clientName;
    this.modelName = modelName;
    this.tokens = tokens;
  }

  public String getClientName() {
    return clientName;
  }

  public void setClientName(String clientName) {
    this.clientName = clientName;
  }

  public String getModelName() {
    return modelName;
  }

  public void setModelName(String modelName) {
    this.modelName = modelName;
  }

  public long getTokens() {
    return tokens;
  }

  public void setTokens(long tokens) {
    this.tokens = tokens;
  }
}
