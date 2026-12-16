package mokiyoki.enhancedanimals.model.modeldata;

import com.google.common.collect.Maps;
import com.mojang.math.Vector3f;
import mokiyoki.enhancedanimals.model.animation.AnimationInstance;

import java.util.Map;

public class AnimalModelData {
    public Map<String, Vector3f> offsets = Maps.newHashMap();
    public Phenotype phenotype;
    public float growthAmount;
    public float size = 1.0F;
    public boolean sleeping = false;
    public boolean blink = false;
    public boolean collar = false;
    public boolean bridle = false;
    public boolean blanket = false;
    public SaddleType saddle = SaddleType.NONE;
    public boolean chests = false;
    public long clientGameTime = 0;
    public float random;
    public int isEating = 0;
    public boolean earTwitchSide = true;
    public int earTwitchTimer = 0;
    public boolean tailSwishSide = true;
    public int tailSwishTimer = 0;
    public int sleepDelay = -1;
    public boolean isWet = false;
    public float dryness = 1.0F;
    public int wetTicks = 0;
    public boolean hasEnviromentCubes = false;

    public AnimationInstance<?> animationInstance() {
        return null;
    }
}
