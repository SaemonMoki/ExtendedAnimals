package mokiyoki.enhancedanimals.model.animation.debug;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Matrix4f;
import mokiyoki.enhancedanimals.model.animation.Joint;
import mokiyoki.enhancedanimals.model.animation.AnimalRig;
import mokiyoki.enhancedanimals.model.animation.ModelPartLinks;
import mokiyoki.enhancedanimals.model.util.WrappedModelPart;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class SkeletonRecorder {
    private static final Map<Integer, Recording> RECORDINGS = new HashMap<>();
    private static final Deque<Joint> PARENTS = new ArrayDeque<>();
    private static Recording current;
    private static ModelPartLinks currentPartLinks;

    private SkeletonRecorder() {
    }

    public static void begin(int entityId, ModelPartLinks partLinks, AnimalRig body) {
        if (!AnimationDebug.isRecordingSkeletons()) {
            return;
        }
        current = new Recording(new ArrayList<>(), new ArrayList<>(body.debugPoints()));
        currentPartLinks = partLinks;
        PARENTS.clear();
        RECORDINGS.put(entityId, current);
    }

    public static void end() {
        current = null;
        currentPartLinks = null;
        PARENTS.clear();
    }

    public static Joint enter(WrappedModelPart part, PoseStack.Pose pose) {
        if (current == null) {
            return null;
        }
        Joint joint = currentPartLinks.jointOf(part);
        if (joint == null) {
            return null;
        }
        current.joints().add(new JointSnapshot(joint, PARENTS.peek(), new Matrix4f(pose.pose())));
        PARENTS.push(joint);
        return joint;
    }

    public static void exit(Joint joint) {
        if (joint != null && !PARENTS.isEmpty()) {
            PARENTS.pop();
        }
    }

    public static Recording take(int entityId) {
        return RECORDINGS.remove(entityId);
    }

    public static void clear() {
        RECORDINGS.clear();
    }

    public record JointSnapshot(Joint joint, Joint parent, Matrix4f matrix) {
    }

    public record Recording(List<JointSnapshot> joints, List<AnimalRig.DebugPoint> points) {
        public JointSnapshot find(Joint joint) {
            for (JointSnapshot snapshot : this.joints) {
                if (snapshot.joint() == joint) {
                    return snapshot;
                }
            }
            return null;
        }
    }
}
