package newhorizon.expand.block.turrets;

import arc.math.Angles;
import arc.math.Interp;
import arc.math.Mathf;
import mindustry.world.blocks.defense.turrets.ItemTurret;

public class FiringSlowTurret extends ItemTurret {
    public float fireRotateFract = 0.35f;
    public Interp fireRotateInterp = Interp.pow3Out;

    public FiringSlowTurret(String name) {
        super(name);
    }

    public class FiringSlowTurretBuild extends ItemTurretBuild {
        @Override
        protected void turnToTarget(float targetRot) {
            float recovery = fireRotateInterp == null
                    ? 1f - curRecoil
                    : fireRotateInterp.apply(Interp.reverse.apply(curRecoil));

            rotation = Angles.moveToward(rotation, targetRot,
                    rotateSpeed * delta() * potentialEfficiency * Mathf.lerp(Mathf.clamp(fireRotateFract), 1f, recovery));
        }
    }
}
