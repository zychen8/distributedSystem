# {{classname}}

All URIs are relative to *https://virtserver.swaggerhub.com/IGORTON/AlbumStore/1.1*

Method | HTTP request | Description
------------- | ------------- | -------------
[**Review**](LikeApi.md#Review) | **Post** /review/{likeornot}/{albumID} | 

# **Review**
> Review(ctx, likeornot, albumID)


like or dislike album

### Required Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **ctx** | **context.Context** | context for authentication, logging, cancellation, deadlines, tracing, etc.
  **likeornot** | **string**| like or dislike album | 
  **albumID** | **string**| albumID | 

### Return type

 (empty response body)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

