//                                        **Problem Statement**

// You are given an array nums of non-negative integers and an integer k.

// An array is called special if the bitwise OR of all of its elements is at least k.

// Return the length of the shortest special non-empty subarray of nums, or return -1 if no special subarray exists.

 

// Example 1:

// Input: nums = [1,2,3], k = 2

// Output: 1

// Explanation:

// The subarray [3] has OR value of 3. Hence, we return 1.

// Example 2:

// Input: nums = [2,1,8], k = 10

// Output: 3

// Explanation:

// The subarray [2,1,8] has OR value of 11. Hence, we return 3.

// Example 3:

// Input: nums = [1,2], k = 0

// Output: 1

// Explanation:

// The subarray [1] has OR value of 1. Hence, we return 1.

 

// Constraints:

// 1 <= nums.length <= 2 * 105
// 0 <= nums[i] <= 109
// 0 <= k <= 109

import java.util.HashMap;

class Solution {
    public int minimumSubarrayLength(int[] nums, int k) {
        int n = nums.length;
        // Map: OR value -> rightmost (largest) starting index ending at previous step
        HashMap<Integer, Integer> prev = new HashMap<>();

        int minlen = Integer.MAX_VALUE;

        for (int i = 0; i < n; i++) {
            HashMap<Integer, Integer> curr = new HashMap<>();

            for (int preVal : prev.keySet()) {
                int newVal = preVal | nums[i];
                int lastPos = prev.get(preVal);

                // Same OR alag-alag start indices se ban sakta hai (aur HashMap order random hota hai),
                // isliye shortest subarray ke liye hamesha max (latest/rightmost) starting index rakho.
                int bestStart = Math.max(curr.getOrDefault(newVal, -1), lastPos);

                if (newVal >= k && (i - bestStart + 1) < minlen) {
                    minlen = i - bestStart + 1;
                }

                curr.put(newVal, bestStart);
            }

            // Single element subarray [i..i]
            if (nums[i] >= k) {
                return 1; // Shortest possible length 1 mil gayi
            }
            curr.put(nums[i], i);

            prev = curr;
        }

        return minlen == Integer.MAX_VALUE ? -1 : minlen;
    }
}

/*
 * ============================================================
 * NOTES: LeetCode 3097 — Shortest Subarray With OR at Least K II
 * ============================================================
 *
 * 1. Pattern Variation (Log Trick — Optimization vs Counting):
 *    - GCD / LCM wale problems me hum frequency store karte the:
 *      Map<Value, Count>
 *    - Yahan shortest subarray length chahiye, isliye hum
 *      rightmost (largest) starting index store karte hain:
 *      Map<OR_Value, Max_Start_Index>
 *    - Reason: Same right end `i` aur same `OR` ke liye jitna bada
 *      start index hoga, length (i - startIdx + 1) utni hi chhoti hogi.
 *
 * 2. Why Math.max(curr.getOrDefault(newVal, -1), lastPos) is mandatory:
 *    - Ek hi `i` iteration ke andar do alag `preVal` naye `nums[i]` ke
 *      saath OR hokar same `newVal` bana sakte hain.
 *    - Java ke HashMap me keySet() ka iteration order guaranteed nahi hota.
 *    - Agar direct `curr.put(newVal, lastPos)` kar diya, toh chhota
 *      (purana) start index bade (latest) start index ko overwrite kar
 *      dega → galat (lambi) length aa jayegi!
 *
 * 3. Complexity:
 *    - Time:  O(N * log M) ≈ O(30 * N)  (OR value max ~30 baar change hoti hai)
 *    - Space: O(log M) ≈ O(30)          (prev aur curr maps ke liye)
 *
 * 4. Alternative Approach:
 *    - Sliding Window + int[32] bit-frequency array bhi yahan kaam karta hai
 *      (O(32 * N) time, O(1) space), kyunki set bits ko add/remove karke
 *      window ka OR maintain kiya ja sakta hai.
 *
 * 5. Edge Case:
 *    - Agar `nums[i] >= k` ho toh shortest length 1 hi hogi → direct return 1.
 *    - Agar koi subarray na mile toh return -1.
 */
