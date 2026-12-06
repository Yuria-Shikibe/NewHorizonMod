package newhorizon.expand.bullets;

public interface BehaviorHolder {
    BulletBehavior behavior();

    default <T extends BulletBehavior> T findBehavior(Class<T> type) {
        return behavior().find(type);
    }
}
