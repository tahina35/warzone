package ca.concordia.fantm.warzone.domain.playerbehavior;

import ca.concordia.fantm.warzone.application.factory.ServiceFactory;
import ca.concordia.fantm.warzone.domain.contract.GameplayStorage;
import ca.concordia.fantm.warzone.domain.service.IssueOrderService;
import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;
import java.util.Map;

/** Factory for creating {@link PlayerBehavior} instances based on a behavior identifier. */
public class PlayerBehaviorFactory {

  private final GameplayStorage d_gameplayStorage;

  /**
   * Constructs a PlayerBehaviorFactory with the specified gameplay storage.
   *
   * @param p_gameplayStorage the gameplay storage instance
   */
  public PlayerBehaviorFactory(GameplayStorage p_gameplayStorage) {
    this.d_gameplayStorage = p_gameplayStorage;
  }

  private static final Map<String, Class<? extends PlayerBehavior>> BEHAVIORS = new HashMap<>();

  static {
    BEHAVIORS.put("random", ExamplePlayerBehavior.class);
    BEHAVIORS.put("aggressive", AggressivePlayerBehavior.class);
    BEHAVIORS.put("benevolent", ExamplePlayerBehavior.class);
    BEHAVIORS.put("cheater", ExamplePlayerBehavior.class);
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
          .getConstructor(IssueOrderService.class, GameplayStorage.class)
          .newInstance(ServiceFactory.createIssueOrderService(), d_gameplayStorage);
    } catch (InstantiationException
        | NoSuchMethodException
        | InvocationTargetException
        | IllegalAccessException e) {
      throw new RuntimeException(e);
    }
  }
}
