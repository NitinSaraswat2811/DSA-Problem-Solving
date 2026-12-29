//                                **Problem Statement**
// Given an integer array nums and an integer k, return the number of subarrays of nums where the least common multiple of the subarray's elements is k.

// A subarray is a contiguous non-empty sequence of elements within an array.

// The least common multiple of an array is the smallest positive integer that is divisible by all the array elements.

 

// Example 1:

// Input: nums = [3,6,2,7,1], k = 6
// Output: 4
// Explanation: The subarrays of nums where 6 is the least common multiple of all the subarray's elements are:
// - [3,6,2,7,1]
// - [3,6,2,7,1]
// - [3,6,2,7,1]
// - [3,6,2,7,1]
// Example 2:

// Input: nums = [3], k = 2
// Output: 0
// Explanation: There are no subarrays of nums where 2 is the least common multiple of all the subarray's elements.
 

// Constraints:

// 1 <= nums.length <= 1000
// 1 <= nums[i], k <= 1000
 
// Given an integer array nums and an integer k, return the number of subarrays of nums where the least common multiple of the subarray's elements is k.

// A subarray is a contiguous non-empty sequence of elements within an array.

// The least common multiple of an array is the smallest positive integer that is divisible by all the array elements.

 

// Example 1:

// Input: nums = [3,6,2,7,1], k = 6
// Output: 4
// Explanation: The subarrays of nums where 6 is the least common multiple of all the subarray's elements are:
// - [3,6,2,7,1]
// - [3,6,2,7,1]
// - [3,6,2,7,1]
// - [3,6,2,7,1]
// Example 2:

// Input: nums = [3], k = 2
// Output: 0
// Explanation: There are no subarrays of nums where 2 is the least common multiple of all the subarray's elements.
 

// Constraints:

// 1 <= nums.length <= 1000
// 1 <= nums[i], k <= 1000
 



class Solution {
    public int subarrayLCM(int[] nums, int k) {
        HashMap<Long, Integer> prev = new HashMap<>();
        int ans = 0;

        for (int i = 0; i < nums.length; i++) {
            if (k % nums[i] != 0) {
                //agar koi k se hi badi value aa gyi to vo to lcm ko ulta badhayegi aur chhoti aa gyi jo k ko divide nhi kar rhi to vo bhi mera LCM k nhi degi kuchh aur hi degi   
                prev.clear();
                continue;
            }
            HashMap<Long, Integer> curr = new HashMap<>();
            curr.put((long) nums[i], 1);

            for (long preLCM : prev.keySet()) {
                long newLCM = (preLCM / GCD(preLCM, nums[i])) * nums[i];

                if (newLCM > k) {
                    continue;
                }
                //ab yahan par hum pichhle sab arrays ki frequency lenge jinka lcm preLCM k barabar tha, ab preLCM aur nums[i] ka LCM newLCM h to un sabhi subarrays ka bhi to yhi hoga 

                int freq = prev.get(preLCM);
                //kyoki hum purane par iterate kar rhe h aur nye modifications keval curr vale map me add kar rhe h to fir isey bhi curr me add karenge

                curr.put(newLCM, curr.getOrDefault(newLCM, 0) + freq);
            }

            ans += curr.getOrDefault((long) k, 0);

            prev = curr;
        }
        return ans;
    }

    public long GCD(long a, long b) {
        if (a == 0) {
            return b;
        }
        return GCD(b % a, a);
    }
}
