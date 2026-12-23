package kr.asmbl.quadautils.dialog;

import java.util.LinkedHashMap;
import java.util.Map;

/** 다이얼로그 제목 → 마지막 스크롤 자리. 오래 안 본 창부터 잊는다. */
public final class ScrollMemory {
	public static final int MAX = 32;

	private final Map<String, Double> amounts = new LinkedHashMap<>(16, 0.75f, true) {
		@Override
		protected boolean removeEldestEntry(Map.Entry<String, Double> eldest) {
			return size() > MAX;
		}
	};

	public void put(String title, double amount) {
		amounts.put(title, amount);
	}

	/** 모르는 창은 0(맨 위). */
	public double get(String title) {
		return amounts.getOrDefault(title, 0.0);
	}
}
