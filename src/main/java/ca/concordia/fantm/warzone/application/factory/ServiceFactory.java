package ca.concordia.fantm.warzone.application.factory;

import ca.concordia.fantm.warzone.application.context.GameplayContext;
import ca.concordia.fantm.warzone.application.context.MapEditorContext;
import ca.concordia.fantm.warzone.domain.playerbehavior.PlayerBehaviorFactory;
import ca.concordia.fantm.warzone.domain.service.CardsService;
import ca.concordia.fantm.warzone.domain.service.mapSerializer.DominationMapSerializer;
import ca.concordia.fantm.warzone.domain.service.ExecuteOrderService;
import ca.concordia.fantm.warzone.domain.service.GameplayService;
import ca.concordia.fantm.warzone.domain.service.IssueOrderService;
import ca.concordia.fantm.warzone.domain.service.MapEditorService;
import ca.concordia.fantm.warzone.domain.service.ReinforcementsService;
import ca.concordia.fantm.warzone.domain.service.RoundService;
import ca.concordia.fantm.warzone.domain.service.TournamentService;
import ca.concordia.fantm.warzone.domain.service.ValidateMapService;
import ca.concordia.fantm.warzone.infrastructure.DominationFileMapStorage;

/**
 * A factory class for creating instances of various services used in the application. This class
 * provides static factory methods to instantiate different service objects, ensuring that they are
 * properly initialized with the necessary contexts where required.
 */
public class ServiceFactory {

  /** The singleton instance of {@link RoundService} */
  private static RoundService RoundServiceInstance;

  /** The singleton instance of {@link TournamentService} */
  private static TournamentService TournamentServiceInstance;

  /**
   * Returns a singleton instance of RoundService, constructed with a GameplayService dependency.
   * Note: Not thread safe
   *
   * @return the singleton RoundService instance
   */
  public static RoundService getRoundService() {
    if (RoundServiceInstance == null) {
      GameplayService gameplayService = createGameplayService();
      RoundServiceInstance = new RoundService(gameplayService);
    }
    return RoundServiceInstance;
  }

  /**
   * Returns a singleton instance of {@link TournamentService}, constructed with a GameplayService
   * dependency. Note: Not thread safe
   *
   * @return the singleton RoundService instance
   */
  public static TournamentService getTournamentService() {
    if (TournamentServiceInstance == null) {
      TournamentServiceInstance =
          new TournamentService(
              createGameplayService(),
              new DominationFileMapStorage(),
              createValidateMapService(),
              new PlayerBehaviorFactory(GameplayContext.getInstance()),
              GameplayContext.getInstance());
    }
    return TournamentServiceInstance;
  }

  /** Constructs a new ServiceFactory */
  public ServiceFactory() {}

  /**
   * Creates and returns an instance of {@link CardsService}.
   *
   * @return a new {@code CardsService} instance.
   */
  public static CardsService createCardsService() {
    return new CardsService(GameplayContext.getInstance());
  }

  /**
   * Creates and returns an instance of {@link GameplayService}.
   *
   * @return a new {@code GameplayService} instance.
   */
  public static GameplayService createGameplayService() {
    return new GameplayService(GameplayContext.getInstance());
  }

  /**
   * Creates and returns an instance of {@link ExecuteOrderService}.
   *
   * @return a new {@code ExecuteOrderService} instance.
   */
  public static ExecuteOrderService createExecuteOrderService() {
    return new ExecuteOrderService();
  }

  /**
   * Creates and returns an instance of {@link IssueOrderService}.
   *
   * @return a new {@code IssueOrderService} instance.
   */
  public static IssueOrderService createIssueOrderService() {
    return new IssueOrderService(GameplayContext.getInstance());
  }

  /**
   * Creates and returns an instance of {@link ReinforcementsService}. This service is initialized
   * with the singleton {@link GameplayContext}.
   *
   * @return a new {@code ReinforcementsService} instance.
   */
  public static ReinforcementsService createReinforcementsService() {
    return new ReinforcementsService(GameplayContext.getInstance());
  }

  /**
   * Creates and returns an instance of {@link ValidateMapService}.
   *
   * @return a new {@code ValidateMapService} instance.
   */
  public static ValidateMapService createValidateMapService() {
    return new ValidateMapService();
  }

  /**
   * Creates and returns an instance of {@link MapEditorService}. This service is initialized with
   * the singleton {@link MapEditorContext}.
   *
   * @return a new {@code MapEditorService} instance.
   */
  public static MapEditorService createMapEditorService() {
    return new MapEditorService(MapEditorContext.getInstance());
  }

  /**
   * Creates and returns an instance of {@link DominationMapSerializer}.
   *
   * @return a new {@code DominationMapSerializer} instance.
   */
  public static DominationMapSerializer createDominationMapSerializer() {
    return new DominationMapSerializer();
  }
}
