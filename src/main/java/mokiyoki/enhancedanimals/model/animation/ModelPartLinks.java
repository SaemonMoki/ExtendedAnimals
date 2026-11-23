package mokiyoki.enhancedanimals.model.animation;

import mokiyoki.enhancedanimals.model.util.WrappedModelPart;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;

import java.util.LinkedHashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;

public final class ModelPartLinks {
    private final Class<? extends Joint> jointType;
    private final Map<Joint, WrappedModelPart> parts = new LinkedHashMap<>();
    private final Map<Joint, PartPose> modelDefaults = new LinkedHashMap<>();
    private final Map<WrappedModelPart, Joint> jointsByPart = new IdentityHashMap<>();

    public ModelPartLinks(Class<? extends Joint> jointType) {
        Joint.allOf(jointType);
        this.jointType = jointType;
    }

    public Class<? extends Joint> jointType() {
        return this.jointType;
    }

    public ModelPartLinks bind(Joint joint, WrappedModelPart part) {
        if (joint.getClass() != this.jointType) {
            throw new IllegalArgumentException(joint.getClass().getSimpleName() + "." + joint.name() + " can't be bound in " + this.jointType.getSimpleName() + " part links");
        }
        if (joint.isVirtual()) {
            throw new IllegalArgumentException(joint + " is a virtual joint and can't be bound to a model part");
        }
        this.parts.put(joint, part);
        this.modelDefaults.put(joint, part.modelPart.storePose());
        this.jointsByPart.put(part, joint);
        return this;
    }

    public boolean has(Joint joint) {
        return this.parts.containsKey(joint);
    }

    public WrappedModelPart part(Joint joint) {
        return this.parts.get(joint);
    }

    public Set<Joint> joints() {
        return this.parts.keySet();
    }

    public Joint jointOf(WrappedModelPart part) {
        return this.jointsByPart.get(part);
    }

    public Joint jointNamed(String modelPartName) {
        for (Map.Entry<Joint, WrappedModelPart> entry : this.parts.entrySet()) {
            if (entry.getValue().boxName.equals(modelPartName)) {
                return entry.getKey();
            }
        }
        for (Joint joint : Joint.allOf(this.jointType)) {
            if (joint.name().equalsIgnoreCase(modelPartName)) {
                return joint;
            }
        }
        return null;
    }

    public void writeModelDefaults(Pose pose) {
        for (Map.Entry<Joint, PartPose> entry : this.modelDefaults.entrySet()) {
            Joint joint = entry.getKey();
            PartPose p = entry.getValue();
            pose.moveTo(joint, p.x, p.y, p.z);
            pose.rotateTo(joint, p.xRot, p.yRot, p.zRot);
        }
    }

    public void apply(Pose pose) {
        for (Map.Entry<Joint, WrappedModelPart> entry : this.parts.entrySet()) {
            Joint joint = entry.getKey();
            ModelPart part = entry.getValue().modelPart;
            part.x = pose.x(joint);
            part.y = pose.y(joint);
            part.z = pose.z(joint);
            part.xRot = pose.xRot(joint);
            part.yRot = pose.yRot(joint);
            part.zRot = pose.zRot(joint);
        }
    }
}
