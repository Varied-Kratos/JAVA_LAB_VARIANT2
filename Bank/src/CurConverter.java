public interface CurConverter {
    public void rub_to_cur(String cur) throws UnknownCurrency;
    public void cur_to_rub(String cur) throws UnknownCurrency;
}
