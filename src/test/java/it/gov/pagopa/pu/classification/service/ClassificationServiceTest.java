package it.gov.pagopa.pu.classification.service;

import it.gov.pagopa.pu.classification.dto.*;
import it.gov.pagopa.pu.classification.dto.filters.ClassificationPaidInstallmentsFilterDTO;
import it.gov.pagopa.pu.classification.dto.filters.ExportClassificationsFilterDTO;
import it.gov.pagopa.pu.classification.dto.filters.OffsetDateTimeIntervalFilter;
import it.gov.pagopa.pu.classification.dto.filters.TreasuredClassificationFilterDTO;
import it.gov.pagopa.pu.classification.dto.generated.PagedClassificationPaidInstallmentsView;
import it.gov.pagopa.pu.classification.dto.generated.PagedClassificationView;
import it.gov.pagopa.pu.classification.dto.generated.PagedFullClassificationView;
import it.gov.pagopa.pu.classification.dto.generated.PagedTreasuredClassification;
import it.gov.pagopa.pu.classification.enums.DataEventType;
import it.gov.pagopa.pu.classification.event.dto.DataEventRequestDTO;
import it.gov.pagopa.pu.classification.event.producer.DataEventsProducerService;
import it.gov.pagopa.pu.classification.mapper.pages.PagedClassificationPaidInstallmentsViewMapper;
import it.gov.pagopa.pu.classification.mapper.pages.TreasuredClassificationMapper;
import it.gov.pagopa.pu.classification.model.Classification;
import it.gov.pagopa.pu.classification.model.view.classification.ClassificationPaidInstallmentsView;
import it.gov.pagopa.pu.classification.model.view.TreasuredClassificationView;
import it.gov.pagopa.pu.classification.repository.ClassificationRepository;
import it.gov.pagopa.pu.classification.repository.view.*;
import it.gov.pagopa.pu.classification.repository.view.classification.ClassificationDetailViewPIIRepository;
import it.gov.pagopa.pu.classification.repository.view.classification.ClassificationPaidInstallmentsViewRepository;
import it.gov.pagopa.pu.classification.repository.view.classification.ClassificationViewPIIRepository;
import it.gov.pagopa.pu.classification.repository.view.classification.FullClassificationViewPIIRepository;
import it.gov.pagopa.pu.classification.utils.TestUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import uk.co.jemos.podam.api.PodamFactory;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClassificationServiceTest {

  @Mock
  private ClassificationViewPIIRepository classificationViewPIIRepositoryMock;
  @Mock
  private FullClassificationViewPIIRepository fullClassificationViewPIIRepositoryMock;
  @Mock
  private TreasuredClassificationViewRepository treasuredClassificationViewRepositoryMock;
  @Mock
  private TreasuredClassificationMapper treasuredClassificationMapperMock;
  @Mock
  private ClassificationDetailViewPIIRepository classificationDetailViewPIIRepositoryMock;
  @Mock
  private ClassificationPaidInstallmentsViewRepository classificationPaidInstallmentsViewRepositoryMock;
  @Mock
  private PagedClassificationPaidInstallmentsViewMapper pagedClassificationPaidInstallmentsViewMapperMock;
  @Mock
  private ClassificationRepository classificationRepositoryMock;
  @Mock
  private DataEventsProducerService dataEventsProducerServiceMock;

  private ClassificationService service;

  private final PodamFactory podamFactory = TestUtils.getPodamFactory();

  @BeforeEach
  void setUp() {
    service = new ClassificationServiceImpl(
      classificationViewPIIRepositoryMock,
      fullClassificationViewPIIRepositoryMock,
      treasuredClassificationViewRepositoryMock,
      treasuredClassificationMapperMock,
      classificationDetailViewPIIRepositoryMock,
      classificationPaidInstallmentsViewRepositoryMock,
      pagedClassificationPaidInstallmentsViewMapperMock,
      classificationRepositoryMock,
      dataEventsProducerServiceMock);
  }

  @Test
  void whenGetPagedClassificationViewThenOk() {
    // Arrange
    Long organizationId = 1L;
    String operatorExternalUserId = "operator123";

    Pageable pageable = PageRequest.of(0, 10);
    ExportClassificationsFilterDTO filterDTO = podamFactory.manufacturePojo(ExportClassificationsFilterDTO.class);
    PagedClassificationView pagedClassificationView = podamFactory.manufacturePojo(PagedClassificationView.class);

    when(classificationViewPIIRepositoryMock.getPagedClassificationView(
      organizationId,
      filterDTO,
      pageable))
      .thenReturn(pagedClassificationView);

    // Act
    PagedClassificationView result = service.getPagedClassificationView(organizationId, operatorExternalUserId, filterDTO, pageable, null);

    // Assert
    assertNotNull(result);
    assertEquals(pagedClassificationView, result);

    // Verify that the method was called with the correct parameters
    verify(classificationViewPIIRepositoryMock, times(1)).getPagedClassificationView(
      organizationId,
      filterDTO,
      pageable);
  }

  @Test
  void whenGetPagedFullClassificationViewThenOk() {
    // Arrange
    Long organizationId = 1L;
    String operatorExternalUserId = "operator123";

    Pageable pageable = PageRequest.of(0, 10);
    ExportClassificationsFilterDTO filterDTO = podamFactory.manufacturePojo(ExportClassificationsFilterDTO.class);
    PagedFullClassificationView pagedFullClassificationView = podamFactory.manufacturePojo(PagedFullClassificationView.class);

    when(fullClassificationViewPIIRepositoryMock.getPagedFullClassificationView(
      organizationId,
      filterDTO,
      pageable))
      .thenReturn(pagedFullClassificationView);

    // Act
    PagedFullClassificationView result = service.getPagedFullClassificationView(organizationId, operatorExternalUserId, filterDTO, pageable, null);

    // Assert
    assertNotNull(result);
    assertEquals(pagedFullClassificationView, result);

    // Verify that the method was called with the correct parameters
    verify(fullClassificationViewPIIRepositoryMock, times(1)).getPagedFullClassificationView(
      organizationId,
      filterDTO,
      pageable);
  }


  @Test
  void whenGetPagedTreasuredClassificationThenOk() {
    // given
    Long organizationId = 1L;
    Pageable pageable = PageRequest.of(0, 10);
    TreasuredClassificationFilterDTO filterDTO = podamFactory.manufacturePojo(
      TreasuredClassificationFilterDTO.class);
    Page<TreasuredClassificationView> pagedTreasuredClassifications = new PageImpl<>(List.of(podamFactory.manufacturePojo(
      TreasuredClassificationView.class)));
    PagedTreasuredClassification expectedResult = podamFactory.manufacturePojo(PagedTreasuredClassification.class);

    when(treasuredClassificationViewRepositoryMock.getTreasuredClassifications(
      organizationId,
      filterDTO,
      pageable))
      .thenReturn(pagedTreasuredClassifications);
    when(treasuredClassificationMapperMock.map2PagedTreasuredClassification(pagedTreasuredClassifications))
      .thenReturn(expectedResult);

    // when
    PagedTreasuredClassification result = service.getPagedTreasuredClassification(organizationId, filterDTO, pageable);

    // then
    assertNotNull(result);
    assertEquals(expectedResult, result);

    verify(treasuredClassificationViewRepositoryMock, times(1)).getTreasuredClassifications(
      organizationId,
      filterDTO,
      pageable);
  }

  @Test
  void whenGetClassificationDetailViewThenOk() {
    Long organizationId = 1L;
    Long classificationId = 1L;
    ClassificationDetailViewDTO classificationDetailViewDTO = podamFactory.manufacturePojo(ClassificationDetailViewDTO.class);

    when(classificationDetailViewPIIRepositoryMock.getClassificationDetailView(organizationId, classificationId))
      .thenReturn(classificationDetailViewDTO);

    ClassificationDetailViewDTO result = service.getClassificationDetailView(organizationId, classificationId);

    assertNotNull(result);
    assertEquals(classificationDetailViewDTO, result);

    verify(classificationDetailViewPIIRepositoryMock, times(1)).getClassificationDetailView(organizationId, classificationId);
  }

  @Test
  void givenParamsWhenGetClassificationPaidInstallmentsViewThenReturnView() {
    Long organizationId = 1L;
    String debtPositionTypeOrgCode = "ORG_CODE";
    String iuv = "IUV123";
    OffsetDateTime paymentFrom = OffsetDateTime.now().minusDays(1);
    OffsetDateTime paymentTo = OffsetDateTime.now();
    OffsetDateTime receiptCreationDateTimeFrom = OffsetDateTime.now().minusDays(2);
    OffsetDateTime receiptCreationDateTimeTo = OffsetDateTime.now();
    Set<String> iuds = Set.of("IUD1", "IUD2");
    Pageable pageable = PageRequest.of(0, 10);

    OffsetDateTimeIntervalFilter paymentInterval =
      new OffsetDateTimeIntervalFilter(paymentFrom, paymentTo);
    OffsetDateTimeIntervalFilter receiptCreationDateTimeInterval =
            new OffsetDateTimeIntervalFilter(receiptCreationDateTimeFrom, receiptCreationDateTimeTo);

    ClassificationPaidInstallmentsFilterDTO filter = ClassificationPaidInstallmentsFilterDTO.builder()
      .iuv(iuv)
      .debtPositionTypeOrgCode(debtPositionTypeOrgCode)
      .paymentDateTimeIntervalFilter(paymentInterval)
      .receiptCreationDateIntervalFilter(receiptCreationDateTimeInterval)
      .iuds(iuds)
      .build();

    List<ClassificationPaidInstallmentsView> content =
      List.of(podamFactory.manufacturePojo(ClassificationPaidInstallmentsView.class));

    Page<ClassificationPaidInstallmentsView> paged =
      new PageImpl<>(content, pageable, 1);

    PagedClassificationPaidInstallmentsView expected =
      podamFactory.manufacturePojo(PagedClassificationPaidInstallmentsView.class);

    Mockito.when(classificationPaidInstallmentsViewRepositoryMock.findPaidInstallments(
        organizationId, filter, pageable))
      .thenReturn(paged);

    Mockito.when(pagedClassificationPaidInstallmentsViewMapperMock.map(paged))
      .thenReturn(expected);

    PagedClassificationPaidInstallmentsView result = service.getPaidInstallmentsView(
      organizationId, filter, pageable);

    assertNotNull(result);
    assertEquals(expected, result);
  }

  @Test
  void givenListOfClassificationsWhenSaveAllThenOk() {
    List<Classification> classificationList = List.of(podamFactory.manufacturePojo(Classification.class));

    Mockito.when(classificationRepositoryMock.saveAll(classificationList))
      .thenReturn(classificationList);

    List<Classification> result = service.saveAll(classificationList);

    assertNotNull(result);
    verify(dataEventsProducerServiceMock, times(1))
      .notifyClassificationEvent(result, new DataEventRequestDTO(DataEventType.TRANSFER_CLASSIFICATION_LABELS,
        String.format("List of classifications with IUD: %s and transferIndex: %d",result.getFirst().getIud(), result.getFirst().getTransferIndex())));
  }
}
