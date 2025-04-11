package ca.concordia.fantm.warzone.domain.playerbehavior;

import ca.concordia.fantm.warzone.application.factory.ServiceFactory;
import ca.concordia.fantm.warzone.domain.contract.GameplayStorage;
import ca.concordia.fantm.warzone.domain.service.GameplayService;
import ca.concordia.fantm.warzone.domain.service.IssueOrderService;
import java.io.Serializable;
import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;
import java.util.Map;

/** Factory for creating {@link PlayerBehavior} instances based on a behavior identifier. */
public class PlayerBehaviorFactory implements Serializable {

  /** The abstraction for managing player storage in a gameplay session */
  private final GameplayStorage d_gameplayStorage;

  /** The service for gameplay operations */
  private final GameplayService d_gameplayService;

  /**
   * Constructs a PlayerBehaviorFactory with the specified gameplay storage.
   *
   * @param p_gameplayStorage the gameplay storage instance
   */
  public PlayerBehaviorFactory(GameplayStorage p_gameplayStorage) {
    this.d_gameplayStorage = p_gameplayStorage;
    this.d_gameplayService = new GameplayService(p_gameplayStorage, this); // Pass this factory
  }

  private static final Map<String, Class<? extends PlayerBehavior>> BEHAVIORS = new HashMap<>();

  static {
    BEHAVIORS.put("random", RandomPlayerBehavior.class);
    BEHAVIORS.put("aggressive", AggressivePlayerBehavior.class);
    BEHAVIORS.put("benevolent", Benevolent.class);
    BEHAVIORS.put("cheater", Cheater.class);
  }

  /**
   * Creates a {@link PlayerBehavior} instance based on the provided behavior identifier.
   *
   * @param p_behavior the behavior identifier (e.g., "random", "aggressive")
   * @return a new instance of PlayerBehavior corresponding to the specified type
   * @throws IllegalArgumentException if the provided behavior is null or invalid
   * @throws RuntimeException if instantiation fails due to reflection errors
   */
  public PlayerBehavior create(String p_behavior) {
    if (p_behavior == null) {
      throw new IllegalArgumentException("Behavior cannot be null");
    }
    Class<? extends PlayerBehavior> l_behaviorClass = BEHAVIORS.get(p_behavior);
    if (l_behaviorClass == null) {
      throw new IllegalArgumentException("Invalid behavior: " + p_behavior);
    }
    try {
      return l_behaviorClass
          .getConstructor(IssueOrderService.class, GameplayStorage.class, GameplayService.class)
          .newInstance(
              ServiceFactory.createIssueOrderService(), d_gameplayStorage, d_gameplayService);
    } catch (InstantiationException
        | NoSuchMethodException
        | InvocationTargetException
        | IllegalAccessException e) {
      throw new RuntimeException(e);
    }
  }
}
