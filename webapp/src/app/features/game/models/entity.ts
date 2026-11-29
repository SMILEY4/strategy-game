import type {ExtendedHexPosition} from "@app/features/game/models/hex-position.ts";

export interface Entity {
    id: number,
    owner: number | null,
    position: ExtendedHexPosition,
    components: EntityComponent[],
    capabilities: Capability[],
}

export interface Capability {
    key: string,
    tier: number,
}

export type EntityComponent =
    | { type: "settlement", name: string, isRealmCapital: boolean }
    | { type: "tile-improvement", key: string, administeringSettlement: number }


export type ExtractComponent<T extends EntityComponent['type']> = Extract<EntityComponent, { type: T }>;

export const EntityUtils = {

    hasComponent: <T extends EntityComponent["type"]>(entity: Entity, type: T): boolean => {
        return entity.components.some(it => it.type === type);
    },

    getComponent: <T extends EntityComponent["type"]>(entity: Entity, type: T): ExtractComponent<T> | null => {
        return (entity.components.find(it => it.type === type) ?? null) as (ExtractComponent<T> | null);
    },

    getComponentOrThrow: <T extends EntityComponent["type"]>(entity: Entity, type: T): ExtractComponent<T> => {
        const component = (entity.components.find(it => it.type === type) ?? null) as (ExtractComponent<T> | null);
        if(component) {
           return component;
        } else {
            throw new Error(`Could not find component '${type}' for entity '${entity.id}'.`)
        }
    },

};
