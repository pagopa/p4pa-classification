package it.gov.pagopa.pu.classification.connector.workflowhub.config;

import it.gov.pagopa.pu.classification.config.json.JsonConfig;
import it.gov.pagopa.pu.classification.connector.BaseApiHolderTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WorkflowHubApisHolderTest extends BaseApiHolderTest {

  private WorkflowHubApisHolder apisHolder;
  private WorkflowHubApiClientConfig apiClientConfig;

  @BeforeEach
  void setUp() {
    apiClientConfig = WorkflowHubApiClientConfig.builder()
      .baseUrl("http://example.com")
      .maxAttempts(3)
      .printBodyWhenError(true)
      .build();
    apisHolder = new WorkflowHubApisHolder(apiClientConfig, restClientBuilder, new JsonConfig().objectMapperJackson3());

    verifyApplicationNameConfiguration(apisHolder.getClassificationApi(null));
  }

  @Test
  void testRetryConfiguration() {
    assertRetry(apiClientConfig,
      accessToken -> apisHolder.getClassificationApi(accessToken)
        .assessmentsClassification(1L, "IUV", "IUD")
    );
  }

  @Test
  void testClientErrorHandling() {
    assertClientErrorTranscodedWithoutRetry(accessToken -> apisHolder.getClassificationApi(accessToken)
        .assessmentsClassification(1L, "IUV", "IUD")
    );
  }

  @Test
  void whenGetClassificationApiThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
    assertAuthenticationShouldBeSetInThreadSafeMode(
      accessToken -> apisHolder.getClassificationApi(accessToken)
        .assessmentsClassification(1L, "IUV", "IUD"),
      apisHolder::unload);
  }

}
