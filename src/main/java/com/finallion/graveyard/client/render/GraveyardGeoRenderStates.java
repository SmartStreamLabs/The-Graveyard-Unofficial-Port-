package com.finallion.graveyard.client.render;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.GeoRenderState;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public final class GraveyardGeoRenderStates {
    private GraveyardGeoRenderStates() {
    }

    public static <T> T getAnimatable(GeoRenderState renderState, Class<T> type) {
        if (renderState instanceof WithAnimatable state && type.isInstance(state.getAnimatable())) {
            return type.cast(state.getAnimatable());
        }

        return null;
    }

    public interface WithAnimatable {
        Object getAnimatable();
    }

    public static class Block extends BlockEntityRenderState implements GeoRenderState, WithAnimatable {
        private final Map<DataTicket<?>, Object> data = new HashMap<>();
        private Object animatable;

        public void setAnimatable(Object animatable) {
            this.animatable = animatable;
        }

        @Override
        public Object getAnimatable() {
            return this.animatable;
        }

        @Override
        public Map<DataTicket<?>, Object> getDataMap() {
            return this.data;
        }

        @Override
        public <D> void addGeckolibData(DataTicket<D> dataTicket, D value) {
            GeoRenderState.super.addGeckolibData(dataTicket, value);
        }

        @Override
        public boolean hasGeckolibData(DataTicket<?> dataTicket) {
            return GeoRenderState.super.hasGeckolibData(dataTicket);
        }

        @Override
        public <D> D getGeckolibData(DataTicket<D> dataTicket) {
            return GeoRenderState.super.getGeckolibData(dataTicket);
        }

        @Override
        public <D> D getOrDefaultGeckolibData(DataTicket<D> dataTicket, D defaultValue) {
            return GeoRenderState.super.getOrDefaultGeckolibData(dataTicket, defaultValue);
        }

        @Override
        public <D> D getOrDefaultGeckolibData(DataTicket<D> dataTicket, Supplier<D> defaultValue) {
            return GeoRenderState.super.getOrDefaultGeckolibData(dataTicket, defaultValue);
        }
    }

    public static class Entity extends LivingEntityRenderState implements GeoRenderState, WithAnimatable {
        private final Map<DataTicket<?>, Object> data = new HashMap<>();
        private Object animatable;

        public void setAnimatable(Object animatable) {
            this.animatable = animatable;
        }

        @Override
        public Object getAnimatable() {
            return this.animatable;
        }

        @Override
        public Map<DataTicket<?>, Object> getDataMap() {
            return this.data;
        }

        @Override
        public <D> void addGeckolibData(DataTicket<D> dataTicket, D value) {
            GeoRenderState.super.addGeckolibData(dataTicket, value);
        }

        @Override
        public boolean hasGeckolibData(DataTicket<?> dataTicket) {
            return GeoRenderState.super.hasGeckolibData(dataTicket);
        }

        @Override
        public <D> D getGeckolibData(DataTicket<D> dataTicket) {
            return GeoRenderState.super.getGeckolibData(dataTicket);
        }

        @Override
        public <D> D getOrDefaultGeckolibData(DataTicket<D> dataTicket, D defaultValue) {
            return GeoRenderState.super.getOrDefaultGeckolibData(dataTicket, defaultValue);
        }

        @Override
        public <D> D getOrDefaultGeckolibData(DataTicket<D> dataTicket, Supplier<D> defaultValue) {
            return GeoRenderState.super.getOrDefaultGeckolibData(dataTicket, defaultValue);
        }
    }
}
