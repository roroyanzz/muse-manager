package id.roroyanz.musemanager;

final class SlotActivities {
    private static final Class<?>[] CLASSES = {Slot0Activity.class, Slot1Activity.class, Slot2Activity.class, Slot3Activity.class, Slot4Activity.class, Slot5Activity.class, Slot6Activity.class, Slot7Activity.class, Slot8Activity.class, Slot9Activity.class, Slot10Activity.class, Slot11Activity.class};
    private SlotActivities() {}
    static Class<?> classForSlot(int slot) {
        if (slot < 0 || slot >= CLASSES.length) throw new IllegalArgumentException("Slot tidak valid");
        return CLASSES[slot];
    }
}
