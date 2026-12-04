package uiPackage;

record UiChoice(long id, String label) {
    @Override
    public String toString() { return label; }
}
