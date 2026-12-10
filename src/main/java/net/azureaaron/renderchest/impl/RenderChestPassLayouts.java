package net.azureaaron.renderchest.impl;

import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.pipeline.RenderPassLayout;

public class RenderChestPassLayouts {
	public static final RenderPassLayout MODIFIED_MAIN;
	public static final RenderPassLayout.Subpass OUTLINE_DEPTH_SUBPASS;

	static {
		RenderPassLayout.Builder builder = new RenderPassLayout.Builder("Render Chest Modified Main Pass");
		RenderPassLayout.Builder.Attachment mainColour = builder.withAttachment(GpuFormat.RGBA8_UNORM);
		RenderPassLayout.Builder.Attachment mainDepth = builder.withAttachment(GpuFormat.D32_FLOAT);
		RenderPassLayout.Builder.Attachment customDepth = builder.withAttachment(GpuFormat.D32_FLOAT);

		RenderPassLayout.Builder.Subpass mainPass1 = builder.withSubpass("Main #1");
		mainPass1.withColorAttachment(mainColour);
		mainPass1.withDepthAttachment(mainDepth);

		RenderPassLayout.Builder.Subpass outlineDepthPass = builder.withSubpass("Outline Depth Blit");
		outlineDepthPass.withDepthAttachment(customDepth);
		outlineDepthPass.withInputAttachment(mainDepth);

		RenderPassLayout.Builder.Subpass mainPass2 = builder.withSubpass("Main #2");
		mainPass2.withColorAttachment(mainColour);
		mainPass2.withDepthAttachment(mainDepth);

		MODIFIED_MAIN = builder.build();
		OUTLINE_DEPTH_SUBPASS = MODIFIED_MAIN.subpass(outlineDepthPass.index());
	}
}
