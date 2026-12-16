package mokiyoki.enhancedanimals.renderer.texture;

public final class Clip implements TextureNode {

    private final TextureGrouping grouping;
    private final TextureGroup baseTexture;
    private final TextureGroup content;

    Clip(TextureBuilder builder, TextureGrouping grouping) {
        this.grouping = grouping;
        this.baseTexture = new TextureGroup(builder, grouping.part(0));
        this.content = new TextureGroup(builder, grouping.part(1));
    }

    @Override
    public TextureGrouping grouping() {
        return grouping;
    }

    public TextureGroup baseTexture() {
        return baseTexture;
    }

    public TextureGroup content() {
        return content;
    }
}
