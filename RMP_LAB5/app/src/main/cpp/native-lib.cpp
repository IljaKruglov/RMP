#include <jni.h>
#include <vector>
#include <cstdlib>
#include <ctime>
#include <string>
#include <android/log.h>

#define LOG_TAG "InsertionSort"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)

const int MIN_VALUE = -1023;
const int MAX_VALUE = 1024;

extern "C" JNIEXPORT jintArray JNICALL
Java_com_example_insertionsort_MainActivity_generateNativeArray(
        JNIEnv *env,
        jobject /* this */,
        jint n) {

    std::srand(std::time(nullptr));

    jintArray result = env->NewIntArray(n);
    if (result == nullptr) {
        return nullptr;
    }

    jint *array = env->GetIntArrayElements(result, nullptr);
    for (int i = 0; i < n; i++) {
        array[i] = MIN_VALUE + std::rand() % (MAX_VALUE - MIN_VALUE + 1);
    }

    env->ReleaseIntArrayElements(result, array, 0);
    return result;
}

extern "C" JNIEXPORT jintArray JNICALL
Java_com_example_insertionsort_MainActivity_sortNativeArray(
        JNIEnv *env,
        jobject /* this */,
        jintArray array,
        jint n) {

    // Создаем новый массив для результата
    jintArray result = env->NewIntArray(n);
    jint *sortedArr = env->GetIntArrayElements(result, nullptr);

    // Копируем исходный массив
    jint *originalArr = env->GetIntArrayElements(array, nullptr);
    for (int i = 0; i < n; i++) {
        sortedArr[i] = originalArr[i];
    }

    // Алгоритм сортировки вставками
    for (int i = 1; i < n; i++) {
        int key = sortedArr[i];
        int j = i - 1;

        while (j >= 0 && sortedArr[j] > key) {
            sortedArr[j + 1] = sortedArr[j];
            j = j - 1;
        }
        sortedArr[j + 1] = key;
    }

    // Освобождаем ресурсы
    env->ReleaseIntArrayElements(array, originalArr, JNI_ABORT);
    env->ReleaseIntArrayElements(result, sortedArr, 0);

    LOGI("Массив успешно отсортирован");
    return result;
}