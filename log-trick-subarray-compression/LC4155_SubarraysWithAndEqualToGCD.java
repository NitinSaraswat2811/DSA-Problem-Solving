//                                            **Problem Statement**
// You are given an integer array nums.

// Return the number of subarrays a of nums in which the bitwise AND of all elements in a equals gcd(a).

// Two subarrays are different if they start or end at different indices.

 

// Example 1:

// Input: nums = [2,6,3]

// Output: 4

// Explanation:

// The following subarrays have equal bitwise AND and GCD:

// Subarray	Bitwise AND	GCD
// [2]	2	2
// [6]	6	6
// [3]	3	3
// [2, 6]	2	2
// Therefore, the answer is 4.

// Example 2:

// Input: nums = [1,3,7]

// Output: 5

// Explanation:

// The following subarrays have equal bitwise AND and GCD:

// Subarray	Bitwise AND	GCD
// [1]	1	1
// [3]	3	3
// [7]	7	7
// [1, 3]	1	1
// [1, 3, 7]	1	1
// Therefore, the answer is 5.

// Example 3:

// Input: nums = [4,4,4]

// Output: 6

// Explanation:

// Since all elements are equal, every subarray has bitwise AND and GCD equal to 4. Therefore, the answer is 6.

 

// Constraints:

// 1 <= nums.length <= 105
// 1 <= nums[i] <= 109    


class Solution {
    public long countSubarrays(int[] nums) {
        int[][] prev = new int[70][3];
        int[][] curr = new int[70][3];

        int prevlen = 0;
        int currlen = 0;

        long ans = 0;

        for (int i = 0; i < nums.length; i++) {

            currlen = 0;

            curr[currlen][0] = nums[i];
            curr[currlen][1] = nums[i];
            curr[currlen][2] = 1;
            currlen++;
            ans += 1;

            for (int j = 0; j < prevlen; j++) {
                int newAnd = prev[j][0] & nums[i];
                int newGCD = getGCD(prev[j][1], nums[i]);

                int freq = prev[j][2];
                if (newAnd == newGCD) {
                    ans += freq;
                }

                if (currlen > 0 && curr[currlen - 1][0] == newAnd && curr[currlen - 1][1] == newGCD) {
                    curr[currlen - 1][2] += freq;
                } else {
                    curr[currlen][0] = newAnd;
                    curr[currlen][1] = newGCD;
                    curr[currlen][2] = freq;
                    currlen++;
                }
            }

            int[][] temp1 = prev;
            prev = curr;
            curr = temp1;

            prevlen = currlen;
        }

        return ans;
    }

    public int getGCD(int a, int b) {
        if (a == 0) {
            return b;
        }
        return getGCD(b % a, a);
    }
}



//                                    **Important Points**

// # Count Subarrays Where Bitwise AND == GCD

// **Problem:** Ek array `nums` diya hai. Humein aise saare contiguous subarrays ka **count** nikalna hai jinka **Bitwise AND (`&`) == GCD** ho.

// Ye problem **Log Trick (Subarray State Compression)** ka ek advanced variation hai — kyunki yahan humein **ek nahi, balki do monotonic operations (`AND` aur `GCD`)** ko ek saath track karna hota hai.

// ---

// ## 💡 Core Intuition (2 Operations Saath Me Kaise?)

// Pehle sirf ek operation (`OR`, `AND`, `GCD`, ya `LCM`) tha, jo kisi fixed right endpoint `i` par at most **~30 baar** change hota tha.

// Yahan dono operations ek saath hain:
// - **Bitwise AND (`&`):** Har change par kam se kam **1 bit `1 → 0`** hoti hai → max **~30 changes**.
// - **GCD:** Har change par value kam se kam (in wrost case) **aadhi (`/ 2`)** hoti hai → max **~30 changes**, ya fir change hi na ho fir to problem hi nhi h usi state se kaam hota jayega future me.

// Donon milkar bhi kisi fixed right endpoint `i` par **at most ~60–64 distinct `(AND, GCD)` pairs** hi bana sakte hain!  
//kyoki ye dono monotonically decrese karte h, ek baar agar koi ghat gya to fir nhi badhega aur dono alag alag max to max 30-32 baar ghat skte h to 30+30 
//30*30 tab banta jab har ek gcd ya har ek AND k liye sabhi gcd (g1,g2,g3,....gn) possible hote but esa nhi h kyoki ye monotonic h bcz har ek AND k liye ya to gcd vhi rahge ya fir aane vale time me decrease ho jayega 
// *(Isliye safe side ke liye array size **`70`** rakhte hain.)*

// ---

// ## 🛠️ Data Structure: `int[70][3]`

// Java me `HashMap<Long, Integer>` (bit-packed key) bhi chal jayega, par zero-overhead aur maximum speed ke liye **`int[70][3]`** sabse best hai:

// - `prev[j][0]` = **`andVal`**
// - `prev[j][1]` = **`gcdVal`**
// - `prev[j][2]` = **`freq`** (kitne subarrays is exact `(AND, GCD)` pair par khatam hue)

// ---

// ## ⚠️ Common Galtiyan Jo Avoid Karni Hain

// 1. **Array size `32` nahi, `70` rakho:** Kyunki `AND` aur `GCD` alag-alag steps par change ho sakte hain, toh distinct pairs `32` se zyada (~60 tak) ja sakte hain.
// 2. **`&` (AND) vs `|` (OR):** `newAnd = prev[j][0] & nums[i];` — galti se `|` mat lagana.
// 3. **`prev[j][2]` se `freq` padho, `curr[j][2]` se nahi.**
// 4. **Naye bucket me `1` nahi, `freq` daalo:** `curr[currlen][2] = freq;`
// 5. **Answer loop ke andar update karo:**
//    - Single-element subarray `[nums[i]]` ke liye `AND == GCD == nums[i]` hota hai, isliye bahar **`ans += 1;`**.
//    - Purane extended pairs `curr[1..currlen-1]` me se koi bhi valid ho sakta hai (sirf `curr[currlen - 1]` nahi), isliye loop ke andar **`if (newAnd == newGCD) ans += freq;`**.

// ---

// ## ⏱️ Complexity Analysis

// - **Time Complexity:** `O(N * log M)` *(practically `~60 * N` operations)*
// - **Space Complexity:** `O(log M)` *(fixed `int[70][3]` reusable arrays — zero extra allocation)*

// ---

// ## 🔁 Quick Note: `HashMap<Long, Integer>` Alternative

// Agar `int[70][3]` ki jagah `HashMap` use karna ho, toh `(andVal, gcdVal)` ko ek hi `long` key me bit-pack kar sakte hain:
// ```java
// long key = (((long) andVal) << 32) | (gcdVal & 0xFFFFFFFFL);
                                     
