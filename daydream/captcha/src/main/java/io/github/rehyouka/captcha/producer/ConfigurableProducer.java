/*
 * Copyright 2026 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.github.rehyouka.captcha.producer;

import com.google.code.kaptcha.BackgroundProducer;
import com.google.code.kaptcha.GimpyEngine;
import com.google.code.kaptcha.impl.DefaultKaptcha;
import com.google.code.kaptcha.text.TextProducer;
import com.google.code.kaptcha.text.WordRenderer;
import com.google.code.kaptcha.util.Config;

import java.awt.*;
import java.awt.geom.Line2D;
import java.awt.image.BufferedImage;

import jakarta.annotation.Nonnull;

/**
 * @author william
 * @see DefaultKaptcha
 * @since 8/7/2024
 */
public class ConfigurableProducer extends AbstractKaptchaProducer {
    private WordRenderer wordRenderer;
    private GimpyEngine gimpyEngine;
    private BackgroundProducer backgroundProducer;
    private Integer width, height;
    private Boolean isBorderDrawn;
    private Color borderColor;
    private Integer borderThickness;
    protected TextProducer textProducer;

    @Override
    protected void afterConfigSet(@Nonnull Config config) {
        this.wordRenderer = config.getWordRendererImpl();
        this.gimpyEngine = config.getObscurificatorImpl();
        this.backgroundProducer = config.getBackgroundImpl();
        this.width = config.getWidth();
        this.height = config.getHeight();
        this.isBorderDrawn = config.isBorderDrawn();
        this.borderColor = config.getBorderColor();
        this.borderThickness = config.getBorderThickness();
        this.textProducer = config.getTextProducerImpl();
    }

    @Override
    public BufferedImage createImage(String text) {
        BufferedImage bi = this.wordRenderer.renderWord(text, this.width, this.height);
        bi = this.gimpyEngine.getDistortedImage(bi);
        bi = this.backgroundProducer.addBackground(bi);
        Graphics2D graphics = bi.createGraphics();
        if (this.isBorderDrawn) {
            this.drawBox(graphics);
        }
        return bi;
    }

    @Override
    public String createText() {
        return this.textProducer.getText();
    }

    private void drawBox(Graphics2D graphics) {
        graphics.setColor(this.borderColor);

        if (this.borderThickness != 1) {
            BasicStroke stroke = new BasicStroke((float) this.borderThickness);
            graphics.setStroke(stroke);
        }

        Line2D line1 = new Line2D.Double(0, 0, 0, (double) this.width);
        graphics.draw(line1);
        Line2D line2 = new Line2D.Double(0, 0, this.width, 0);
        graphics.draw(line2);
        line2 = new Line2D.Double(0, this.height - 1, this.width, this.height - 1);
        graphics.draw(line2);
        line2 = new Line2D.Double(width - 1, this.height - 1, width - 1, 0);
        graphics.draw(line2);
    }
}
