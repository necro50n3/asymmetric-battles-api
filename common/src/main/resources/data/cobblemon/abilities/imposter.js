{
    onSwitchIn(pokemon) {
        this.effectState.switchingIn = true;
    },
    onStart(pokemon) {
        if (!this.effectState.switchingIn) return;
        let target = pokemon.side.foe.active[pokemon.side.foe.active.length - 1 - pokemon.position];
        if (!target) target = pokemon.side.foes().find(foe => !foe.fainted);
        if (target) pokemon.transformInto(target, this.dex.abilities.get('imposter'));
        this.effectState.switchingIn = false;
    },
    flags: {failroleplay: 1, noreceiver: 1, noentrain: 1, notrace: 1},
    name: "Imposter",
    rating: 5,
    num: 150,
}