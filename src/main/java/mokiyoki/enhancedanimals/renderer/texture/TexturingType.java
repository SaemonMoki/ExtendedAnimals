package mokiyoki.enhancedanimals.renderer.texture;

public enum TexturingType {

    //Group texturing types

    MERGE_GROUP, //the default for groups, simply merges each image into each other via pixel blending
    MASK_GROUP, //the grouping used for alpha masking layering. The first image(grouped images) in the group is treated as the mask the other group will be applied against it
    CLIP_GROUP, //the grouping used for clipped layering. The second group is merged onto the first group while keeping the first group's alpha, so it never fills its transparent areas
    AVERAGE_GROUP, //this grouping will average the individual pixels for all textures in the group
    CUTOUT_GROUP, //a layer that merges its textures to cutout the textures in its sub-group
    DYE_GROUP,
    APPLY_PHEOMELANIN, //A layer that attempts to generate correct pheomelanin appearance

    //Layer texturing types

    APPLY_RED, //a layer specific type, used to apply a red blend to an individual texture from global rgb
    APPLY_BLACK, //a layer specific type, used to apply a black blend to an individual texture from global rgb
    APPLY_SHADE_MELANIN, //a layer specific type, used to apply a black blend to an individual texture from global rgb with legacy cow pattern shading
    APPLY_COLLAR_COLOUR, //a layer specific type, used to apply the collar colour to an individual texture from global rgb
    APPLY_BRIDLE_COLOUR, //a layer specific type, used to apply the bridle colour to an individual texture from global rgb
    APPLY_SADDLE_COLOUR, //a layer specific type, used to apply the saddle colour to an individual texture from global rgb
    APPLY_EYE_LEFT_COLOUR, //a layer specific type, used to apply the left eye colour to an individual texture from global rgb
    APPLY_EYE_RIGHT_COLOUR, //a layer specific type, used to apply the right eye colour to an individual texture from global rgb
    APPLY_DYE, //a layer specific type, used to apply a dye blend to an individual texture from dye rgb
    APPLY_RGB, //a layer specific type, used to apply an RGB value to an individual texture
    APPLY_RGBA, //a layer specific type, used to apply an RGB value to an individual texture
    APPLY_SHIFT, //a layer specific type, used to apply a hue shift and/or changed alpha to individual texture
    APPLY_SHADING, //a special case layer used for shading
    APPLY_FLIP,
    SHADE_FEATHERS,

    NONE //no special changes
}
